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
            String googleMapsUri)
    {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Text(String text)
    {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OpeningHours(Boolean openNow)
    {
    }
}
