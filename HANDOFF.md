# 交接紀錄(更新:2026-11-29)

## 專案
食物挑選器:Vue 3 + Spring Boot 3 + MySQL。企劃書:`食物挑選器 復刻企劃書(Vue + Spring Boot + MySQL).md`(使用者手上有,不在專案內)。

## 已完成:階段一(後端),全部測試通過
- MySQL 資料庫 `choose_your_food`,root 無密碼,表 `favorite_restaurant` 由 JPA 自動建立。
- 分層(皆在 `src/main/java/com/example/demo/`):
  - `entity/FavoriteRestaurant.java`:Lombok `@Data`,`name`、`category` 有 `@NotBlank`
  - `repository/FavoriteRestaurantRepository.java`:含 `existsByGooglePlaceId`
  - `service/FavoriteRestaurantService.java`:findAll、save(重複檢查)、deleteById、update、findById
  - `controller/FavoriteRestaurantController.java`:`/api/favorites` 的 GET、GET `/{id}`、POST、PUT `/{id}`、DELETE `/{id}`
  - `exception/`:`NotFoundException`(404)、`DuplicateException`(409)、`GlobalExceptionHandler`(含 400 驗證)
  - `config/WebConfig.java`:CORS 允許 `http://localhost:5173`(上線時要改)
- 測試工具:Postman。

## 階段二(Vue 前端)進行中
已完成:
- `frontend/`(Vite + Vue 3 JavaScript)已建立;已裝 vue-router、pinia、axios、element-plus(後三者尚未設定使用)。
- `src/api/http.js`:axios,baseURL `http://localhost:8080/api`。
- `src/api/favorites.js`:`getFavorites()`、`deleteFavorite(id)`。
- `src/App.vue`:顯示餐廳清單(已在瀏覽器確認可顯示,CORS 有效),每項有「刪除」按鈕。
  - 清單部分使用者自己寫了 script;「刪除」按鈕與 `removeRestaurant`、`loadRestaurants` 是 Claude 直接寫的,**刪除按鈕尚未由使用者實測**。

## 下一步(整體 MVP 約 35%,口袋名單前端約 30%)
開始前先問使用者:刪除按鈕實測有沒有問題?想繼續做新功能(A)還是先回頭學 App.vue(B)?(2026-11-06 資料庫剩 2 筆,疑似已按過刪除)

剩餘項目,依建議順序:
1. 前端「新增餐廳」表單:`favorites.js` 加 `createFavorite(data)`(POST),表單 name、category 必填,priceLevel、address、note 選填;送出後重抓清單;顯示後端 400/409 訊息(`error.response.data`)。
2. 前端「編輯」(PUT)。
3. 介面整理:Element Plus、Vue Router(我的名單/附近搜尋 2 頁)、Pinia。
4. 條件篩選(類型、價位、關鍵字,用 `computed`)。
5. 隨機抽一間(顯示卡片與地圖連結)。做完 1~5 就是不需 Google 金鑰、可展示的版本。
6. 附近搜尋後端:申請 Google 金鑰(先把每日配額鎖 50 次以下並設預算警示)、`GET /api/nearby?lat=&lng=&radius=`、Spring `RestClient`、金鑰放環境變數 `GOOGLE_PLACES_API_KEY`,不可進 Git 或前端。
7. 附近搜尋前端:瀏覽器定位、半徑選擇、結果列表與評分;搜尋結果存 Pinia,篩選在前端做。
8. 搜尋結果按「收藏」存進口袋名單(`googlePlaceId` 重複時後端回 409)。
9. 交付:部署(前端 Netlify;後端與 MySQL 用 Zeabur 或 Render)、README、`docs/ai-log.md` 協作日誌(尚未開始)、履歷文字、面試題練習。
10. 進階(選做):搜尋快取、每日呼叫上限、抽籤紀錄、深色模式與手機版。

另:Git 只有初始 commit,其餘都沒提交;建議先 commit 目前進度(使用者尚未回覆是否要做)。每個功能一個小 commit,訊息由使用者自己寫。

## 目前模式:重新學習專案(2026-11-29 起,優先於「下一步」)
使用者想先重新了解整個專案是怎麼做的,所以接手時**先繼續教學,不要直接做新功能**。
- 已教:第 1~3 步整體架構(前端 Vue / 後端 Spring Boot / MySQL 三部分;請求路線 Vue → axios → Controller → Service → Repository → MySQL;5173 / 8080 / 3306 三個位址;CORS 為何需要)。
- 已出小測驗,使用者**尚未回答**:(1) 按「刪除」時請求會經過哪些角色?(2) Controller 為何不直接找 MySQL?接手時先請使用者回答或簡短重述。
- 接著的順序:後端 Entity → Repository → Service → Controller → 例外處理與 CORS → 前端 `http.js`/`favorites.js` → `App.vue`(ref、onMounted、async/await、v-for、@click)。
- 一次只教一小塊,教完用簡單問題確認;用白話,少用術語。

## 待辦(使用者要求)
- 使用者最近較忙,目前 App.vue 的 script 與刪除功能是 Claude 直接寫的。**等使用者有空時,重新逐步教一次**(script setup、ref、onMounted、async/await、v-for、@click),用一小步一小步的方式,不要直接給答案。
- 純設定類的程式可由 Claude 直接寫並解釋(使用者選過 A:直接幫我寫)。

## 環境注意事項
- 啟動後端:VS Code 的 Spring Boot Dashboard 按 ▶;終端機用 `./mvnw spring-boot:run`(`.mvn/wrapper/maven-wrapper.properties` 是 Claude 補的)。
- 啟動前端:新終端機 `cd frontend` 然後 `npm run dev`(5173)。VS Code 重啟 Extension Host 會把前端終端機一起關掉。
- 改 Java code 後要重啟後端;重啟前先停掉舊的,否則 8080 被占用。
- 測試時後端與 MySQL 都必須在跑。
- Node v26、npm 11 已安裝;已裝 VS Code 的 Vue (Official) 擴充套件。

## 小事
- Controller 有一行沒用到的 `import ...RequestParam`,可刪。
