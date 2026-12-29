# 食物挑選器 ChooseYourFood

不知道今天要吃什麼的時候，可以用這個網站搜尋附近的餐廳、篩選，再隨機抽一間。喜歡的店可以收進「我的口袋名單」。

## 功能

- **Google 帳號登入**：登入後才能搜尋和使用口袋名單；每個人的口袋名單只有自己看得到

- **搜尋附近餐廳**：用目前位置搜尋 500 公尺～5 公里內的餐廳（Google Places API）
  - 同時抓「熱門」和「最近」兩份結果，合併並去掉重複的店
- **關鍵字搜尋**：可以填「想吃什麼」（例如火鍋、拉麵），只找跟關鍵字有關的餐廳
  - 自動排除停止營業、只接團餐的店，以及公園、飯店等不是餐廳的地點
  - 類別整理成中式、台式、日式、泰式、小吃店、燒烤、火鍋等常見分類；先看店名（例如「麵館」就是麵食），店名看不出來才用 Google 的類型
- **篩選搜尋結果**：關鍵字、類別、價位、只看營業中、只看有電話的店
- **搜尋結果顯示電話**：用手機點電話可以直接撥號
- **今天吃什麼**：從篩選後的搜尋結果隨機抽一間
- **我的口袋名單**：新增、編輯、刪除、篩選；搜尋結果可以一鍵收藏
- **節省 Google 用量**
  - 同一個位置 24 小時內再搜尋，直接用存起來的結果，不呼叫 Google
  - 每人每天最多搜尋 5 次；全站每月呼叫 Google 的上限可以用環境變數設定，讓自己電腦和上線版本加起來不超過免費額度

## 使用技術

| 部分 | 技術 |
| --- | --- |
| 前端 | Vue 3、Vite、Element Plus、Vue Router、Pinia、axios |
| 後端 | Spring Boot 4（Java 21）、Spring Data JPA、Spring Security（JWT）、Lombok |
| 資料庫 | MySQL |
| 外部服務 | Google Places API (New)、Google 登入（Google Identity Services） |

## 需要先安裝

- Java 21
- Node.js 20.19 以上（或 22.12 以上）
- MySQL 8

## 啟動方式

### 1. 建立資料庫

```sql
CREATE DATABASE choose_your_food;
```

資料表不用自己建，後端啟動時會自動建立。

資料庫的連線網址和帳號密碼設定在 `src/main/resources/application.properties`，預設是本機 `localhost:3306`、帳號 `root`、沒有密碼。跟你的 MySQL 不一樣的話，改成你自己的。

### 2. 設定 Google 金鑰

1. 到 [Google Cloud Console](https://console.cloud.google.com/) 啟用 **Places API (New)**，建立一把 API 金鑰。
2. 在專案根目錄建立 `.env` 檔，內容如下：

```
GOOGLE_PLACES_API_KEY=你的金鑰
```

再加一行登入通行證用的密鑰（至少 32 個字元，可以用 `openssl rand -base64 48` 產生）：

```
JWT_SECRET=一串隨機文字
```

`.env` 已經寫在 `.gitignore` 裡，不會被上傳到 GitHub。**金鑰請不要寫進程式碼或 commit。**

沒有金鑰的話，網站其他功能都能用，只有「搜尋附近餐廳」會顯示錯誤。

### 3. 啟動後端

在專案根目錄執行：

```bash
./mvnw spring-boot:run
```

後端會在 http://localhost:8080 啟動。

### 4. 啟動前端

另外開一個終端機：

```bash
cd frontend
npm install
npm run dev
```

打開 http://localhost:5173 就能使用。

## 環境變數（上線時設定）

在自己電腦上開發時不用設定，全部使用預設值。上線時到部署平台的設定頁填寫：

| 名稱 | 用在 | 說明 | 預設值 |
| --- | --- | --- | --- |
| `GOOGLE_PLACES_API_KEY` | 後端 | Google 金鑰 | （空白） |
| `DB_URL` | 後端 | 資料庫連線網址 | 本機 MySQL |
| `DB_USERNAME` | 後端 | 資料庫帳號 | `root` |
| `DB_PASSWORD` | 後端 | 資料庫密碼 | （空白） |
| `PORT` | 後端 | 後端埠號（部署平台通常會自動設定） | `8080` |
| `SHOW_SQL` | 後端 | 是否在紀錄印出 SQL，上線建議 `false` | `true` |
| `GOOGLE_MONTHLY_LIMIT` | 後端 | 每月最多呼叫 Google 幾次。自己電腦和上線版本各算各的，兩邊加起來不要超過免費額度 1,000 次（建議上線 `800`） | `150` |
| `GOOGLE_DAILY_LIMIT` | 後端 | 每人每天最多搜尋幾次 | `5` |
| `JWT_SECRET` | 後端 | 簽登入通行證的密鑰，至少 32 個字元（**必填**，沒設定後端無法啟動） | 無 |
| `JWT_EXPIRE_DAYS` | 後端 | 登入幾天後要重新登入 | `7` |
| `GOOGLE_CLIENT_ID` | 後端 | Google 登入的用戶端 ID | 專案的用戶端 ID |
| `VITE_GOOGLE_CLIENT_ID` | 前端 | Google 登入的用戶端 ID | 專案的用戶端 ID |
| `CORS_ORIGINS` | 後端 | 允許呼叫後端的前端網址，多個用逗號分開 | `http://localhost:5173` |
| `VITE_API_BASE_URL` | 前端 | 後端網址（建置時寫入） | `http://localhost:8080/api` |

## 執行測試

```bash
./mvnw test
```

- `CategoryMapperTest`：檢查店家類別整理得對不對
- `NearbySearchServiceTest`：檢查搜尋的快取、每日／每月次數上限、參數檢查（用 Mockito 模擬資料庫，不會呼叫 Google）

## API 一覽

除了登入以外，所有 API 都要在請求標頭帶上通行證：`Authorization: Bearer 通行證`。

| 方法 | 網址 | 說明 |
| --- | --- | --- |
| GET | `/api/health` | 健康檢查，用來叫醒休眠中的後端（不用先登入） |
| POST | `/api/auth/google` | 用 Google 登入的證明換通行證（不用先登入） |
| GET | `/api/auth/me` | 取得目前登入的使用者 |
| GET | `/api/favorites` | 取得口袋名單 |
| GET | `/api/favorites/{id}` | 取得一間收藏 |
| POST | `/api/favorites` | 新增收藏 |
| PUT | `/api/favorites/{id}` | 修改收藏 |
| DELETE | `/api/favorites/{id}` | 刪除收藏 |
| GET | `/api/nearby?lat=&lng=&radius=&keyword=` | 搜尋附近餐廳（radius 單位是公尺，500～5000；keyword 可不填，最多 30 字） |
| GET | `/api/nearby/usage` | 查詢自己今天已搜尋次數 |

## 專案結構

```
ChooseYourFood/
├── src/main/java/com/example/demo/
│   ├── controller/   接收前端請求
│   ├── service/      主要邏輯（搜尋、快取、次數上限、類別整理）
│   ├── repository/   讀寫資料庫
│   ├── entity/       資料表對應的類別
│   ├── dto/          傳送資料用的類別
│   ├── exception/    錯誤處理
│   └── config/       登入（Spring Security）、CORS 設定
└── frontend/src/
    ├── views/        頁面
    ├── components/   畫面元件
    ├── stores/       Pinia 狀態管理
    ├── api/          呼叫後端
    └── router/       路由
```
