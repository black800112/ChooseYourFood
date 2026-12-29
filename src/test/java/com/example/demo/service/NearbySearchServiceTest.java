package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.demo.dto.NearbyPlace;
import com.example.demo.entity.SearchCache;
import com.example.demo.entity.UserSearchUsage;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ExternalApiException;
import com.example.demo.exception.TooManyRequestsException;
import com.example.demo.repository.ApiUsageRepository;
import com.example.demo.repository.SearchCacheRepository;
import com.example.demo.repository.UserSearchUsageRepository;

import tools.jackson.databind.json.JsonMapper;

// 測試 NearbySearchService 的「快取、次數上限、參數檢查」。
// 資料庫(Repository)和清快取(SearchCacheCleaner)都用 Mockito 做成假的:
// 不會真的連 MySQL,也不會真的呼叫 Google,所以不會用掉任何搜尋次數。
// 下面每個測試都會在「呼叫 Google 之前」就結束(用快取回傳,或被擋下來丟錯誤)。
class NearbySearchServiceTest
{
    private static final ZoneId TAIPEI = ZoneId.of("Asia/Taipei");

    // 測試用的位置(台北 101 附近)和半徑
    private static final double LAT = 25.033;
    private static final double LNG = 121.565;
    private static final int RADIUS = 2000;
    private static final Long USER_ID = 1L; // 假裝登入的使用者

    private ApiUsageRepository usageRepository;
    private UserSearchUsageRepository userUsageRepository;
    private SearchCacheRepository cacheRepository;
    private SearchCacheCleaner cacheCleaner;
    private JsonMapper jsonMapper;
    private NearbySearchService service;

    // @BeforeEach:每個測試開始前都會先跑這裡,讓每個測試都拿到全新的假物件,互不影響
    @BeforeEach
    void setUp()
    {
        usageRepository = mock(ApiUsageRepository.class);
        userUsageRepository = mock(UserSearchUsageRepository.class);
        cacheRepository = mock(SearchCacheRepository.class);
        cacheCleaner = mock(SearchCacheCleaner.class);
        jsonMapper = JsonMapper.builder().build();
        service = createService("test-key");
    }

    // 建立要測試的 Service:每人每天 5 次、全站每月 950 次、快取 24 小時
    private NearbySearchService createService(String apiKey)
    {
        return new NearbySearchService(apiKey, 5, 950, 24,
                usageRepository, userUsageRepository, cacheRepository, cacheCleaner, jsonMapper);
    }

    // ---------- 快取 ----------

    @Test
    void 有快取時直接回傳_不算次數也不呼叫Google()
    {
        // 準備:假裝資料庫裡有一筆「還沒過期」的快取,裡面有一間餐廳
        List<NearbyPlace> saved = List.of(new NearbyPlace(
                "place-1", "測試麵館", "台北市", 4.5, 100, 1, true, "麵食", null, "02 1234 5678"));
        SearchCache cache = new SearchCache();
        cache.setCacheKey("25.033_121.565_2000");
        cache.setResultJson(jsonMapper.writeValueAsString(saved));
        cache.setExpiresAt(LocalDateTime.now(TAIPEI).plusHours(1));
        when(cacheRepository.findByCacheKey("25.033_121.565_2000")).thenReturn(Optional.of(cache));

        // 執行
        List<NearbyPlace> result = service.search(USER_ID, LAT, LNG, RADIUS, null);

        // 檢查:拿到快取裡的那間餐廳
        assertEquals(1, result.size());
        assertEquals("測試麵館", result.get(0).name());
        // 檢查:完全沒碰到次數的資料表(沒算次數),也沒清快取(清快取只在真的要呼叫 Google 前才做)
        verifyNoInteractions(usageRepository, userUsageRepository);
        verifyNoInteractions(cacheCleaner);
    }

    @Test
    void 快取過期了就不使用()
    {
        // 準備:快取已經過期 1 小時;今天的次數已經用完(讓它在呼叫 Google 前停下來)
        SearchCache expired = new SearchCache();
        expired.setResultJson("[]");
        expired.setExpiresAt(LocalDateTime.now(TAIPEI).minusHours(1));
        when(cacheRepository.findByCacheKey(any())).thenReturn(Optional.of(expired));
        givenTodaySearchCount(5);

        // 檢查:沒有用過期的快取,而是去檢查次數(被擋下來)
        assertThrows(TooManyRequestsException.class, () -> service.search(USER_ID, LAT, LNG, RADIUS, null));
    }

    // ---------- 次數上限 ----------

    @Test
    void 這個人今天已經搜尋5次_第6次被擋下()
    {
        when(cacheRepository.findByCacheKey(any())).thenReturn(Optional.empty());
        givenTodaySearchCount(5);

        TooManyRequestsException e = assertThrows(TooManyRequestsException.class,
                () -> service.search(USER_ID, LAT, LNG, RADIUS, null));
        assertEquals("你今天的搜尋次數已用完(每人每天 5 次),明天再試", e.getMessage());
        // 被擋下來的這次不能算進次數裡
        verify(usageRepository, never()).save(any());
        verify(userUsageRepository, never()).save(any());
    }

    @Test
    void 這個月快用完_不夠一次附近搜尋就被擋下()
    {
        // 附近搜尋一次要呼叫 Google 2 次;這個月已經用了 949 次,949 + 2 > 950
        when(cacheRepository.findByCacheKey(any())).thenReturn(Optional.empty());
        when(usageRepository.sumCallCountSince(any())).thenReturn(949L);

        assertThrows(TooManyRequestsException.class, () -> service.search(USER_ID, LAT, LNG, RADIUS, null));
        verify(usageRepository, never()).save(any());
    }

    // ---------- 參數檢查 ----------

    @Test
    void 半徑太小或太大都會報錯()
    {
        assertThrows(BadRequestException.class, () -> service.search(USER_ID, LAT, LNG, 100, null));
        assertThrows(BadRequestException.class, () -> service.search(USER_ID, LAT, LNG, 6000, null));
        // 參數錯誤時,連快取和次數都不用查
        verifyNoInteractions(cacheRepository, usageRepository, userUsageRepository);
    }

    @Test
    void 經緯度不合理會報錯()
    {
        assertThrows(BadRequestException.class, () -> service.search(USER_ID, 100, LNG, RADIUS, null));
        assertThrows(BadRequestException.class, () -> service.search(USER_ID, LAT, 200, RADIUS, null));
        verifyNoInteractions(cacheRepository, usageRepository);
    }

    @Test
    void 關鍵字超過30個字會報錯()
    {
        String tooLong = "火".repeat(31);

        BadRequestException e = assertThrows(BadRequestException.class,
                () -> service.search(USER_ID, LAT, LNG, RADIUS, tooLong));
        assertEquals("關鍵字最多 30 個字", e.getMessage());
        verifyNoInteractions(cacheRepository, usageRepository);
    }

    @Test
    void 沒設定Google金鑰會報錯()
    {
        NearbySearchService noKeyService = createService("");
        when(cacheRepository.findByCacheKey(any())).thenReturn(Optional.empty());

        assertThrows(ExternalApiException.class, () -> noKeyService.search(USER_ID, LAT, LNG, RADIUS, null));
        // 沒有金鑰就不能搜尋,所以不算次數
        verifyNoInteractions(usageRepository, userUsageRepository);
    }

    // 假裝資料庫裡這個人「今天」已經搜尋了 count 次、全站這個月還沒用多少
    private void givenTodaySearchCount(int count)
    {
        LocalDate today = LocalDate.now(TAIPEI);
        UserSearchUsage userUsage = new UserSearchUsage(USER_ID, today);
        userUsage.setSearchCount(count);
        when(userUsageRepository.findByUserIdAndUsageDate(USER_ID, today)).thenReturn(Optional.of(userUsage));
        when(usageRepository.sumCallCountSince(any())).thenReturn((long) count * 2);
    }
}
