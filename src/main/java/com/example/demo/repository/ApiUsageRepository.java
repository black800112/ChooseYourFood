package com.example.demo.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.ApiUsage;

public interface ApiUsageRepository extends JpaRepository<ApiUsage, LocalDate>
{
    // 算出某一天(含)之後總共呼叫了幾次,用來算「這個月用了幾次」
    @Query("select coalesce(sum(u.callCount), 0) from ApiUsage u where u.usageDate >= :start")
    long sumCallCountSince(@Param("start") LocalDate start);
}
