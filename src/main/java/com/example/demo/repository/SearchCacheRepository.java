package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.SearchCache;

public interface SearchCacheRepository extends JpaRepository<SearchCache, Long>
{
    Optional<SearchCache> findByCacheKey(String cacheKey);
}
