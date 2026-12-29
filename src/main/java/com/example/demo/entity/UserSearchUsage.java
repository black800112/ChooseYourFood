package com.example.demo.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.NoArgsConstructor;

// 每個使用者「某一天」搜尋了幾次(每人每天一筆),用來算每個人的每日上限。
// 全站每月呼叫 Google 的次數另外記在 ApiUsage
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "usage_date" }))
@Data
@NoArgsConstructor
public class UserSearchUsage
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    private int searchCount;

    public UserSearchUsage(Long userId, LocalDate usageDate)
    {
        this.userId = userId;
        this.usageDate = usageDate;
        this.searchCount = 0;
    }
}
