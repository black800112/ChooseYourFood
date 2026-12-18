package com.example.demo.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.demo.dto.GooglePlacesResponse;
import com.example.demo.dto.NearbyPlace;
import com.example.demo.entity.ApiUsage;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ExternalApiException;
import com.example.demo.exception.TooManyRequestsException;
import com.example.demo.repository.ApiUsageRepository;

@Service
public class NearbySearchService
{
    private static final Logger log = LoggerFactory.getLogger(NearbySearchService.class);

    private static final String SEARCH_URL = "https://places.googleapis.com/v1/places:searchNearby";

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
            "places.googleMapsUri");

    private final String apiKey;
    private final int dailyLimit;
    private final ApiUsageRepository usageRepository;
    private final RestClient restClient = RestClient.create();

    // @Value:從 application.properties 讀設定值
    public NearbySearchService(
            @Value("${google.places.api-key}") String apiKey,
            @Value("${google.places.daily-limit}") int dailyLimit,
            ApiUsageRepository usageRepository)
    {
        this.apiKey = apiKey;
        this.dailyLimit = dailyLimit;
        this.usageRepository = usageRepository;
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
        if (apiKey == null || apiKey.isBlank())
        {
            throw new ExternalApiException("後端還沒設定 Google 金鑰");
        }

        // 2. 檢查今天的次數,沒超過才 +1(先記再打,就算 Google 失敗也算一次,比較保險)
        countTodayCall();

        // 3. 呼叫 Google
        Map<String, Object> body = Map.of(
                "includedTypes", List.of("restaurant"),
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

        // 4. 整理成前端要的格式(Google 找不到餐廳時 places 會是 null)
        if (response == null || response.places() == null)
        {
            return List.of();
        }
        return response.places().stream().map(this::toNearbyPlace).toList();
    }

    // synchronized:同時有兩個請求進來時,一個一個處理,次數才不會算錯
    private synchronized void countTodayCall()
    {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Taipei"));
        ApiUsage usage = usageRepository.findById(today).orElse(new ApiUsage(today));
        if (usage.getCallCount() >= dailyLimit)
        {
            throw new TooManyRequestsException("今天的搜尋次數已用完(每天 " + dailyLimit + " 次),明天再試");
        }
        usage.setCallCount(usage.getCallCount() + 1);
        usageRepository.save(usage);
    }

    private NearbyPlace toNearbyPlace(GooglePlacesResponse.Place p)
    {
        String name = p.displayName() != null ? p.displayName().text() : "";
        String category = p.primaryTypeDisplayName() != null ? p.primaryTypeDisplayName().text() : p.primaryType();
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
