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
import com.example.demo.entity.UserSearchUsage;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ExternalApiException;
import com.example.demo.exception.TooManyRequestsException;
import com.example.demo.repository.ApiUsageRepository;
import com.example.demo.repository.SearchCacheRepository;
import com.example.demo.repository.UserSearchUsageRepository;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Service
public class NearbySearchService
{
    private static final Logger log = LoggerFactory.getLogger(NearbySearchService.class);

    private static final String SEARCH_URL = "https://places.googleapis.com/v1/places:searchNearby";
    private static final String TEXT_SEARCH_URL = "https://places.googleapis.com/v1/places:searchText";
    private static final int KEYWORD_MAX_LENGTH = 30;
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
            "places.nationalPhoneNumber",
            "places.location");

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
    private final UserSearchUsageRepository userUsageRepository;
    private final SearchCacheRepository cacheRepository;
    private final SearchCacheCleaner cacheCleaner;
    private final JsonMapper jsonMapper;
    private final RestClient restClient = RestClient.create();

    // @Value:從 application.properties 讀設定值
    public NearbySearchService(
            @Value("${google.places.api-key}") String apiKey,
            @Value("${google.places.daily-limit}") int dailyLimit,
            @Value("${google.places.monthly-limit}") int monthlyLimit,
            @Value("${google.places.cache-hours}") int cacheHours,
            ApiUsageRepository usageRepository,
            UserSearchUsageRepository userUsageRepository,
            SearchCacheRepository cacheRepository,
            SearchCacheCleaner cacheCleaner,
            JsonMapper jsonMapper)
    {
        this.apiKey = apiKey;
        this.dailyLimit = dailyLimit;
        this.monthlyLimit = monthlyLimit;
        this.cacheHours = cacheHours;
        this.usageRepository = usageRepository;
        this.userUsageRepository = userUsageRepository;
        this.cacheRepository = cacheRepository;
        this.cacheCleaner = cacheCleaner;
        this.jsonMapper = jsonMapper;
    }

    // keyword 沒填:附近搜尋(熱門 + 最近,呼叫 Google 2 次)
    // keyword 有填:關鍵字搜尋,例如「火鍋」(呼叫 Google 1 次)
    // userId:目前登入的人(每個人的每日次數分開算)
    public List<NearbyPlace> search(Long userId, double lat, double lng, int radius, String keyword)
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
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.length() > KEYWORD_MAX_LENGTH)
        {
            throw new BadRequestException("關鍵字最多 " + KEYWORD_MAX_LENGTH + " 個字");
        }

        // 2. 先查快取:有而且還沒過期,就直接回傳,不呼叫 Google、也不算次數
        //    有關鍵字的話,關鍵字也算在 key 裡(搜「火鍋」和搜「拉麵」是不同的結果)
        String cacheKey = String.format(Locale.ROOT, "%.3f_%.3f_%d", lat, lng, radius);
        if (!kw.isEmpty())
        {
            cacheKey += "_" + kw.toLowerCase(Locale.ROOT);
        }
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
        // 4. 呼叫 Google
        //    呼叫前順便清掉過期快取:上線後凌晨 4 點後端可能在休眠,定時清理不一定會執行
        cleanExpiredCache();
        List<NearbyPlace> places;
        if (kw.isEmpty())
        {
            // 附近搜尋:熱門前 20 間 + 最近的 20 間,合併後去掉重複
            countSearch(userId, GOOGLE_CALLS_PER_SEARCH);
            List<NearbyPlace> popular = callGoogle(SEARCH_URL, nearbyBody(lat, lng, radius, "POPULARITY"), lat, lng, radius);
            List<NearbyPlace> nearest = callGoogle(SEARCH_URL, nearbyBody(lat, lng, radius, "DISTANCE"), lat, lng, radius);
            places = mergeWithoutDuplicates(popular, nearest);
        }
        else
        {
            // 關鍵字搜尋:Google 照「跟關鍵字有多符合」排,最多 20 間
            countSearch(userId, 1);
            places = callGoogle(TEXT_SEARCH_URL, textSearchBody(kw, lat, lng, radius), lat, lng, radius);
        }

        // 5. 存進快取(同一個 key 已經有舊資料就覆蓋)
        SearchCache cache = cached.orElse(new SearchCache());
        cache.setCacheKey(cacheKey);
        cache.setResultJson(jsonMapper.writeValueAsString(places));
        cache.setExpiresAt(LocalDateTime.now(TAIPEI).plusHours(cacheHours));
        cacheRepository.save(cache);

        return places;
    }

    // 清快取失敗(例如資料庫一時忙碌)不影響搜尋,記下錯誤就好
    private void cleanExpiredCache()
    {
        try
        {
            cacheCleaner.deleteExpiredCache();
        }
        catch (RuntimeException e)
        {
            log.warn("清除過期快取失敗:{}", e.getMessage());
        }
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

    // 附近搜尋要送給 Google 的內容。rankPreference:POPULARITY = 照熱門程度排,DISTANCE = 照距離排
    private Map<String, Object> nearbyBody(double lat, double lng, int radius, String rankPreference)
    {
        return Map.of(
                "includedTypes", List.of("restaurant"),
                "rankPreference", rankPreference,
                "excludedPrimaryTypes", EXCLUDED_PRIMARY_TYPES,
                "maxResultCount", 20,
                "languageCode", "zh-TW",
                "locationRestriction", Map.of(
                        "circle", Map.of(
                                "center", Map.of("latitude", lat, "longitude", lng),
                                "radius", radius)));
    }

    // 關鍵字搜尋要送給 Google 的內容。
    // 關鍵字搜尋的範圍只能用「長方形」,所以用圓的半徑算出外面那個正方形,之後再把正方形角落、圓外面的店濾掉
    private Map<String, Object> textSearchBody(String keyword, double lat, double lng, int radius)
    {
        double latDelta = radius / 111_320.0; // 緯度 1 度大約 111.32 公里
        double lngDelta = radius / (111_320.0 * Math.cos(Math.toRadians(lat))); // 經度 1 度的距離會隨緯度變短
        return Map.of(
                "textQuery", keyword,
                "pageSize", 20,
                "languageCode", "zh-TW",
                "locationRestriction", Map.of(
                        "rectangle", Map.of(
                                "low", Map.of("latitude", lat - latDelta, "longitude", lng - lngDelta),
                                "high", Map.of("latitude", lat + latDelta, "longitude", lng + lngDelta))));
    }

    // 呼叫 Google,把結果過濾、整理成前端要的格式
    private List<NearbyPlace> callGoogle(String url, Map<String, Object> body, double lat, double lng, int radius)
    {
        GooglePlacesResponse response;
        try
        {
            response = restClient.post()
                    .uri(url)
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
                .filter(p -> isInsideCircle(p, lat, lng, radius))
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

    // 店家是不是在搜尋範圍(圓形)裡面。用經緯度算兩點的距離(Haversine 公式,地球當成球體)
    private boolean isInsideCircle(GooglePlacesResponse.Place p, double lat, double lng, int radius)
    {
        if (p.location() == null || p.location().latitude() == null || p.location().longitude() == null)
        {
            return true;
        }
        double earthRadius = 6_371_000; // 公尺
        double dLat = Math.toRadians(p.location().latitude() - lat);
        double dLng = Math.toRadians(p.location().longitude() - lng);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(p.location().latitude())) * Math.pow(Math.sin(dLng / 2), 2);
        double distance = 2 * earthRadius * Math.asin(Math.sqrt(a));
        return distance <= radius;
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

    // 查詢「這個人」今天搜尋了幾次、全站這個月呼叫了 Google 幾次(用快取的搜尋都不算)
    public UsageInfo getUsage(Long userId)
    {
        LocalDate today = LocalDate.now(TAIPEI);
        int todayCount = userUsageRepository.findByUserIdAndUsageDate(userId, today)
                .map(UserSearchUsage::getSearchCount).orElse(0);
        long monthCount = usageRepository.sumCallCountSince(today.withDayOfMonth(1));
        return new UsageInfo(todayCount, dailyLimit, monthCount, monthlyLimit);
    }

    // synchronized:同時有兩個請求進來時,一個一個處理,次數才不會算錯
    // 每日上限算「每個人的搜尋次數」;每月上限算「全站呼叫 Google 的次數」(Google 是照呼叫次數算錢的)
    private synchronized void countSearch(Long userId, int googleCalls)
    {
        LocalDate today = LocalDate.now(TAIPEI);

        long usedThisMonth = usageRepository.sumCallCountSince(today.withDayOfMonth(1));
        if (usedThisMonth + googleCalls > monthlyLimit)
        {
            throw new TooManyRequestsException("這個月網站的搜尋次數已用完,下個月再試");
        }

        UserSearchUsage userUsage = userUsageRepository.findByUserIdAndUsageDate(userId, today)
                .orElse(new UserSearchUsage(userId, today));
        if (userUsage.getSearchCount() >= dailyLimit)
        {
            throw new TooManyRequestsException("你今天的搜尋次數已用完(每人每天 " + dailyLimit + " 次),明天再試");
        }

        // 記下這個人今天的次數,也記下全站今天的次數(每月上限用)
        userUsage.setSearchCount(userUsage.getSearchCount() + 1);
        userUsageRepository.save(userUsage);

        ApiUsage usage = usageRepository.findById(today).orElse(new ApiUsage(today));
        usage.setSearchCount(usage.getSearchCount() + 1);
        usage.setCallCount(usage.getCallCount() + googleCalls);
        usageRepository.save(usage);
    }

    private NearbyPlace toNearbyPlace(GooglePlacesResponse.Place p)
    {
        String name = p.displayName() != null ? p.displayName().text() : "";
        String displayType = p.primaryTypeDisplayName() != null ? p.primaryTypeDisplayName().text() : null;
        String category = CategoryMapper.toCategory(name, p.primaryType(), displayType);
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
                p.googleMapsUri(),
                p.nationalPhoneNumber()); // 電話傳給前端,「只看有電話的店」由使用者在前端自己勾選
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
