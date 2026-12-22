package com.example.demo.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.SearchCache;

public interface SearchCacheRepository extends JpaRepository<SearchCache, Long>
{
    Optional<SearchCache> findByCacheKey(String cacheKey);

    // 刪掉「過期時間在 time 之前」的快取,回傳刪了幾筆。
    // Spring Data 看方法名稱就知道要做什麼:deleteBy + ExpiresAt(欄位)+ Before(小於)
    long deleteByExpiresAtBefore(LocalDateTime time);
}
