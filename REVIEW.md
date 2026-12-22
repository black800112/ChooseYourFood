# 程式碼建議

整體寫得很好：前後端分離、統一錯誤處理、快取與次數上限、金鑰不進版控。以下是可以再進步的地方：

1. **補 README**：寫上需要的環境（Java 21、Node 20+、MySQL）、`.env` 要放的 `GOOGLE_PLACES_API_KEY`、前後端啟動指令。
2. **用 DTO 接收請求**：收藏的 POST/PUT 直接收 Entity，前端可以順便改到 `id`、`createdAt`。建議另寫 `FavoriteRequest`。
3. **命名**：`chooseyourfoodcontroller` 改成 `ChooseYourFoodController`；用不到的 `/api/hello` 可刪除。
4. **清理過期快取**：`search_cache` 過期資料不會被刪，可用 `@Scheduled` 定期清掉。
5. **補測試**：替 `NearbySearchService` 用 Mockito 測「有快取不呼叫 Google」、「超過上限丟例外」、「半徑不合法」。
6. **分開開發/上線設定**：`show-sql`、root 無密碼、CORS 寫死 localhost，上線前用 Spring profile 分開。
7. **篩選別太嚴**：「沒電話就不顯示」可能濾掉不少小店，可考慮做成前端選項。
