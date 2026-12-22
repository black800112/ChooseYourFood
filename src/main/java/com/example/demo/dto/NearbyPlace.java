package com.example.demo.dto;

// 回傳給前端的「附近餐廳」格式:只留前端用得到的欄位
public record NearbyPlace(
        String placeId,
        String name,
        String address,
        Double rating,
        Integer ratingCount,
        Integer priceLevel,
        Boolean openNow,
        String category,
        String mapsUrl,
        String phone)
{
}
