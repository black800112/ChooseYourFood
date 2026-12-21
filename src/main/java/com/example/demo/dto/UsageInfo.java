package com.example.demo.dto;

// 回傳給前端的「搜尋次數」資訊
public record UsageInfo(int todayCount, int dailyLimit, long monthCount, int monthlyLimit)
{
}
