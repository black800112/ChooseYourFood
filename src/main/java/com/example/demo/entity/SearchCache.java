package com.example.demo.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

// 搜尋快取:同一個位置 + 半徑,1 天內再搜就直接用這裡的結果,不呼叫 Google
@Entity
@Data
public class SearchCache
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 例:25.034_121.565_2000(緯度、經度取到小數 3 位,約 100 公尺內算同一個位置)
    @Column(nullable = false, unique = true, length = 100)
    private String cacheKey;

    // 搜尋結果轉成 JSON 文字存起來
    @Column(nullable = false, columnDefinition = "MEDIUMTEXT")
    private String resultJson;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
