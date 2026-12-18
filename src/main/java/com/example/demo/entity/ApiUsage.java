package com.example.demo.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

// 記錄「某一天呼叫了幾次 Google」,一天一筆。存在 MySQL,後端重啟也不會歸零
@Entity
@Data
@NoArgsConstructor
public class ApiUsage
{
    @Id
    private LocalDate usageDate;
    private int callCount;

    public ApiUsage(LocalDate usageDate)
    {
        this.usageDate = usageDate;
        this.callCount = 0;
    }
}
