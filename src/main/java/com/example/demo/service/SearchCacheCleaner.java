package com.example.demo.service;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.repository.SearchCacheRepository;

// 定時清掉過期的搜尋快取。過期的資料程式不會再用,但不刪的話會一直留在資料庫裡越積越多
@Service
public class SearchCacheCleaner
{
    private static final Logger log = LoggerFactory.getLogger(SearchCacheCleaner.class);
    private static final ZoneId TAIPEI = ZoneId.of("Asia/Taipei");

    private final SearchCacheRepository cacheRepository;

    public SearchCacheCleaner(SearchCacheRepository cacheRepository)
    {
        this.cacheRepository = cacheRepository;
    }

    // cron 的六格:秒 分 時 日 月 星期。"0 0 4 * * *" = 每天凌晨 4:00:00(台灣時間)
    // @Transactional:刪除資料要在「交易」裡做,刪到一半出錯會整個復原
    @Scheduled(cron = "0 0 4 * * *", zone = "Asia/Taipei")
    @Transactional
    public void deleteExpiredCache()
    {
        long deleted = cacheRepository.deleteByExpiresAtBefore(LocalDateTime.now(TAIPEI));
        log.info("清除過期的搜尋快取:{} 筆", deleted);
    }
}
