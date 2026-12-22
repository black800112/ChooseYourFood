package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 新增 / 修改收藏時,前端「可以傳」的欄位。
// 沒有 id、createdAt:這兩個由資料庫產生,前端就算傳了也收不到,不會改到別筆資料
public record FavoriteRequest(
        @NotBlank(message = "名稱不能空白")
        @Size(max = 100, message = "名稱最多 100 個字")
        String name,

        @NotBlank(message = "類型不能空白")
        @Size(max = 30, message = "類型最多 30 個字")
        String category,

        @Size(max = 255, message = "地址最多 255 個字")
        String address,

        @Min(value = 1, message = "價位要在 1 到 4 之間")
        @Max(value = 4, message = "價位要在 1 到 4 之間")
        Integer priceLevel,

        @Size(max = 255, message = "Google 地點 id 太長")
        String googlePlaceId,

        @Size(max = 255, message = "地圖連結最多 255 個字")
        String mapsUrl,

        @Size(max = 255, message = "備註最多 255 個字")
        String note)
{
}
