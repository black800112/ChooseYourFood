package com.example.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.demo.dto.GooglePlacesResponse;
import com.example.demo.dto.NearbyPlace;
import com.example.demo.dto.UsageInfo;
import com.example.demo.entity.ApiUsage;
import com.example.demo.entity.SearchCache;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ExternalApiException;
import com.example.demo.exception.TooManyRequestsException;
import com.example.demo.repository.ApiUsageRepository;
import com.example.demo.repository.SearchCacheRepository;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Service
public class NearbySearchService
{
    private static final Logger log = LoggerFactory.getLogger(NearbySearchService.class);

    private static final String SEARCH_URL = "https://places.googleapis.com/v1/places:searchNearby";
    private static final ZoneId TAIPEI = ZoneId.of("Asia/Taipei");
    private static final int GOOGLE_CALLS_PER_SEARCH = 2;

    // 只跟 Google 要這些欄位。要的欄位決定收費等級:有評分、價位、營業中 = Enterprise(每月 1,000 次免費)
    private static final String FIELD_MASK = String.join(",",
            "places.id",
            "places.displayName",
            "places.formattedAddress",
            "places.rating",
            "places.userRatingCount",
            "places.priceLevel",
            "places.currentOpeningHours.openNow",
            "places.primaryType",
            "places.primaryTypeDisplayName",
            "places.googleMapsUri",
            "places.businessStatus",
            "places.nationalPhoneNumber");

    // 第一層:請 Google 排除「主要類型」是這些的地點(例如公園裡有附設餐廳,類型會同時有 park 和 restaurant)
    private static final List<String> EXCLUDED_PRIMARY_TYPES = List.of(
            "park", "tourist_attraction", "amusement_park", "hotel", "lodging",
            "shopping_mall", "department_store", "supermarket", "convenience_store",
            "movie_theater", "night_club", "gym", "catering_service");

    // 第二層:主要類型不是 xxx_restaurant 的話,只有在這份「餐飲類」名單裡才留下
    private static final Set<String> FOOD_TYPES = Set.of(
            "restaurant", "food", "cafe", "coffee_shop", "tea_house", "bakery", "bar", "pub", "wine_bar",
            "bar_and_grill", "meal_takeaway", "meal_delivery", "food_court", "cafeteria", "diner",
            "steak_house", "deli", "sandwich_shop", "bagel_shop", "donut_shop", "ice_cream_shop",
            "dessert_shop", "juice_shop", "confectionery", "chocolate_shop", "acai_shop", "candy_store",
            "snack_bar");

    private final String apiKey;
    private final int dailyLimit;
    private final int monthlyLimit;
    private final int cacheHours;
    private final ApiUsageRepository usageRepository;
    private final SearchCacheRepository cacheRepository;
    private final JsonMapper jsonMapper;
    private final RestClient restClient = RestClient.create();

    // @Value:從 application.properties 讀設定值
    public NearbySearchService(
            @Value("${google.places.api-key}") String apiKey,
            @Value("${google.places.daily-limit}") int dailyLimit,
            @Value("${google.places.monthly-limit}") int monthlyLimit,
            @Value("${google.places.cache-hours}") int cacheHours,
            ApiUsageRepository usageRepository,
            SearchCacheRepository cacheRepository,
            JsonMapper jsonMapper)
    {
        this.apiKey = apiKey;
        this.dailyLimit = dailyLimit;
        this.monthlyLimit = monthlyLimit;
        this.cacheHours = cacheHours;
        this.usageRepository = usageRepository;
        this.cacheRepository = cacheRepository;
        this.jsonMapper = jsonMapper;
    }

    public List<NearbyPlace> search(double lat, double lng, int radius)
    {
        // 1. 檢查參數
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180)
        {
            throw new BadRequestException("經緯度不正確");
        }
        if (radius < 500 || radius > 5000)
        {
            throw new BadRequestException("半徑要在 500 到 5000 公尺之間");
        }

        // 2. 先查快取:有而且還沒過期,就直接回傳,不呼叫 Google、也不算次數
        String cacheKey = String.format(Locale.ROOT, "%.3f_%.3f_%d", lat, lng, radius);
        Optional<SearchCache> cached = cacheRepository.findByCacheKey(cacheKey);
        if (cached.isPresent() && cached.get().getExpiresAt().isAfter(LocalDateTime.now(TAIPEI)))
        {
            log.info("使用快取:{}", cacheKey);
            return jsonMapper.readValue(cached.get().getResultJson(), new TypeReference<List<NearbyPlace>>() {});
        }

        if (apiKey == null || apiKey.isBlank())
        {
            throw new ExternalApiException("後端還沒設定 Google 金鑰");
        }

        // 3. 檢查次數,沒超過才記下來(先記再打,就算 Google 失敗也算,比較保險)
        //    一次搜尋 = 呼叫 Google 2 次(熱門 + 最近)
        countSearch(GOOGLE_CALLS_PER_SEARCH);

        // 4. 呼叫 Google 兩次:熱門前 20 間 + 最近的 20 間,合併後去掉重複
        List<NearbyPlace> popular = callGoogle(lat, lng, radius, "POPULARITY");
        List<NearbyPlace> nearest = callGoogle(lat, lng, radius, "DISTANCE");
        List<NearbyPlace> places = mergeWithoutDuplicates(popular, nearest);

        // 5. 存進快取(同一個 key 已經有舊資料就覆蓋)
        SearchCache cache = cached.orElse(new SearchCache());
        cache.setCacheKey(cacheKey);
        cache.setResultJson(jsonMapper.writeValueAsString(places));
        cache.setExpiresAt(LocalDateTime.now(TAIPEI).plusHours(cacheHours));
        cacheRepository.save(cache);

        return places;
    }

    // 把兩份結果合併:先放 first,再放 second 裡還沒出現過的店(用 placeId 判斷是不是同一間)
    private List<NearbyPlace> mergeWithoutDuplicates(List<NearbyPlace> first, List<NearbyPlace> second)
    {
        Map<String, NearbyPlace> merged = new LinkedHashMap<>();
        for (NearbyPlace p : first)
        {
            merged.putIfAbsent(p.placeId(), p);
        }
        for (NearbyPlace p : second)
        {
            merged.putIfAbsent(p.placeId(), p);
        }
        return new ArrayList<>(merged.values());
    }

    // rankPreference:POPULARITY = 照熱門程度排,DISTANCE = 照距離排
    private List<NearbyPlace> callGoogle(double lat, double lng, int radius, String rankPreference)
    {
        Map<String, Object> body = Map.of(
                "includedTypes", List.of("restaurant"),
                "rankPreference", rankPreference,
                "excludedPrimaryTypes", EXCLUDED_PRIMARY_TYPES,
                "maxResultCount", 20,
                "languageCode", "zh-TW",
                "locationRestriction", Map.of(
                        "circle", Map.of(
                                "center", Map.of("latitude", lat, "longitude", lng),
                                "radius", radius)));

        GooglePlacesResponse response;
        try
        {
            response = restClient.post()
                    .uri(SEARCH_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", FIELD_MASK)
                    .body(body)
                    .retrieve()
                    .body(GooglePlacesResponse.class);
        }
        catch (RestClientException e)
        {
            log.error("呼叫 Google Places 失敗:{}", e.getMessage());
            throw new ExternalApiException("Google 搜尋失敗,請稍後再試");
        }

        // Google 找不到餐廳時 places 會是 null
        if (response == null || response.places() == null)
        {
            return List.of();
        }
        return response.places().stream()
                .filter(p -> isFoodPlace(p.primaryType()))
                .filter(this::isStillOpenForBusiness)
                .filter(this::hasPhone)
                .filter(this::isNotCateringOnly)
                .map(this::toNearbyPlace)
                .toList();
    }

    // 排除停止營業的店:Google 標成「暫停營業」或「永久停業」的,
    // 還有店名裡自己寫了「暫休」「歇業」之類的(有些店只改名字,沒改 Google 的狀態)
    private static final List<String> CLOSED_NAME_WORDS = List.of("暫休", "暫停營業", "停止營業", "歇業", "停業");

    private boolean isStillOpenForBusiness(GooglePlacesResponse.Place p)
    {
        if (p.businessStatus() != null && !p.businessStatus().equals("OPERATIONAL"))
        {
            return false;
        }
        String name = p.displayName() != null ? p.displayName().text() : "";
        return CLOSED_NAME_WORDS.stream().noneMatch(name::contains);
    }

    // 沒有電話的不顯示
    private boolean hasPhone(GooglePlacesResponse.Place p)
    {
        return p.nationalPhoneNumber() != null && !p.nationalPhoneNumber().isBlank();
    }

    // 只接團餐的不顯示:Google 類型是 catering_service(外燴服務)的,上面已經請 Google 排除;
    // 這裡再用店名檢查一次(很多團膳業者類型還是標成 restaurant)
    private static final List<String> CATERING_NAME_WORDS = List.of("團膳", "團餐", "外燴");

    private boolean isNotCateringOnly(GooglePlacesResponse.Place p)
    {
        String name = p.displayName() != null ? p.displayName().text() : "";
        return CATERING_NAME_WORDS.stream().noneMatch(name::contains);
    }

    // 主要類型是餐飲類才留下;Google 沒給主要類型的,因為是用 restaurant 搜到的,也留下
    private boolean isFoodPlace(String primaryType)
    {
        return primaryType == null
                || primaryType.endsWith("_restaurant")
                || FOOD_TYPES.contains(primaryType);
    }

    // 查詢今天搜尋了幾次、這個月呼叫了 Google 幾次(用快取的搜尋都不算)
    public UsageInfo getUsage()
    {
        LocalDate today = LocalDate.now(TAIPEI);
        int todayCount = usageRepository.findById(today).map(ApiUsage::getSearchCount).orElse(0);
        long monthCount = usageRepository.sumCallCountSince(today.withDayOfMonth(1));
        return new UsageInfo(todayCount, dailyLimit, monthCount, monthlyLimit);
    }

    // synchronized:同時有兩個請求進來時,一個一個處理,次數才不會算錯
    // 每日上限算「搜尋次數」;每月上限算「呼叫 Google 的次數」(Google 是照呼叫次數算錢的)
    private synchronized void countSearch(int googleCalls)
    {
        LocalDate today = LocalDate.now(TAIPEI);

        long usedThisMonth = usageRepository.sumCallCountSince(today.withDayOfMonth(1));
        if (usedThisMonth + googleCalls > monthlyLimit)
        {
            throw new TooManyRequestsException("這個月的搜尋次數已用完(每月 " + monthlyLimit + " 次),下個月再試");
        }

        ApiUsage usage = usageRepository.findById(today).orElse(new ApiUsage(today));
        if (usage.getSearchCount() >= dailyLimit)
        {
            throw new TooManyRequestsException("今天的搜尋次數已用完(每天 " + dailyLimit + " 次),明天再試");
        }

        usage.setSearchCount(usage.getSearchCount() + 1);
        usage.setCallCount(usage.getCallCount() + googleCalls);
        usageRepository.save(usage);
    }

    private NearbyPlace toNearbyPlace(GooglePlacesResponse.Place p)
    {
        String name = p.displayName() != null ? p.displayName().text() : "";
        String displayType = p.primaryTypeDisplayName() != null ? p.primaryTypeDisplayName().text() : null;
        String category = CategoryMapper.toCategory(p.primaryType(), displayType);
        Boolean openNow = p.currentOpeningHours() != null ? p.currentOpeningHours().openNow() : null;

        return new NearbyPlace(
                p.id(),
                name,
                p.formattedAddress(),
                p.rating(),
                p.userRatingCount(),
                toPriceNumber(p.priceLevel()),
                openNow,
                category,
                p.googleMapsUri());
    }

    // Google 的價位是文字(例如 PRICE_LEVEL_MODERATE),轉成我們資料表用的 1~4
    private Integer toPriceNumber(String priceLevel)
    {
        if (priceLevel == null)
        {
            return null;
        }
        return switch (priceLevel)
        {
            case "PRICE_LEVEL_INEXPENSIVE" -> 1;
            case "PRICE_LEVEL_MODERATE" -> 2;
            case "PRICE_LEVEL_EXPENSIVE" -> 3;
            case "PRICE_LEVEL_VERY_EXPENSIVE" -> 4;
            default -> null;
        };
    }
}
