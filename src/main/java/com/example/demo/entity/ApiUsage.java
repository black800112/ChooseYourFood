package com.example.demo.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

// 記錄「某一天搜尋了幾次、呼叫了幾次 Google」,一天一筆。存在 MySQL,後端重啟也不會歸零
@Entity
@Data
@NoArgsConstructor
public class ApiUsage
{
    @Id
    private LocalDate usageDate;
    private int searchCount; // 使用者按了幾次搜尋(不含快取)
    private int callCount;   // 實際呼叫 Google 幾次(一次搜尋 = 2 次)

    public ApiUsage(LocalDate usageDate)
    {
        this.usageDate = usageDate;
        this.searchCount = 0;
        this.callCount = 0;
    }
}
