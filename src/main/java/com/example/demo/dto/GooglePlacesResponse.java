package com.example.demo.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Google 回傳的 JSON 長這樣,這裡只寫我們要的欄位;其他欄位忽略
@JsonIgnoreProperties(ignoreUnknown = true)
public record GooglePlacesResponse(List<Place> places)
{
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Place(
            String id,
            Text displayName,
            String formattedAddress,
            Double rating,
            Integer userRatingCount,
            String priceLevel,
            OpeningHours currentOpeningHours,
            String primaryType,
            Text primaryTypeDisplayName,
            String googleMapsUri,
            String businessStatus, // OPERATIONAL 營業中、CLOSED_TEMPORARILY 暫停營業、CLOSED_PERMANENTLY 永久停業
            String nationalPhoneNumber, // 店家電話,例如 02 2345 6789
            LatLng location) // 店家的經緯度
    {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Text(String text)
    {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LatLng(Double latitude, Double longitude)
    {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OpeningHours(Boolean openNow)
    {
    }
}
