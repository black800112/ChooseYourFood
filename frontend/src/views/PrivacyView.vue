<script setup>
// 隱私權政策:不用登入就能看(Google 登入的同意畫面會連到這一頁)
const updatedAt = '2026 年 12 月 29 日'
const githubUrl = 'https://github.com/black800112/ChooseYourFood'
</script>

<template>
  <el-card class="privacy">
    <h2>隱私權政策</h2>
    <p class="meta">最後更新:{{ updatedAt }}</p>

    <p>「食物挑選器」(以下稱「本網站」)是一個個人作品專案,用來搜尋附近餐廳、隨機挑選要吃什麼,並建立自己的口袋名單。本頁說明本網站會收集哪些資料、怎麼使用。</p>

    <h3>1. 收集哪些資料</h3>
    <ul>
      <li><strong>Google 帳號基本資料</strong>:你用 Google 登入時,本網站會取得你的名字、Email、大頭貼網址,以及 Google 帳號的識別編號。本網站<strong>不會</strong>取得你的 Google 密碼。</li>
      <li><strong>口袋名單</strong>:你自己新增或收藏的餐廳資料(名稱、類別、地址、價位、地圖連結、備註)。</li>
      <li><strong>搜尋次數</strong>:你每天搜尋了幾次,用來限制每日搜尋上限。</li>
      <li><strong>位置</strong>:你按「用我的位置搜尋」時,瀏覽器會在你同意後提供目前位置。位置只用來搜尋附近餐廳;為了減少重複搜尋,搜尋結果會以「約 100 公尺範圍的大略位置」暫存 24 小時,之後自動刪除,而且不會跟你的帳號連結。</li>
    </ul>

    <h3>2. 資料怎麼使用</h3>
    <ul>
      <li>讓你登入,並只讓你看到自己的口袋名單。</li>
      <li>在畫面右上角顯示你的名字和大頭貼。</li>
      <li>搜尋附近餐廳、計算每日搜尋次數。</li>
    </ul>
    <p>本網站<strong>不會</strong>販售、出租你的資料,也不會用於廣告。</p>

    <h3>3. 使用的第三方服務</h3>
    <ul>
      <li><strong>Google 登入</strong>:驗證你的身分。</li>
      <li><strong>Google 地圖(Places API)</strong>:提供附近餐廳資料。搜尋時會把位置傳給 Google。</li>
      <li><strong>Netlify、Render、TiDB Cloud</strong>:分別存放本網站的網頁、後端程式和資料庫。</li>
    </ul>
    <p>這些服務各有自己的隱私權政策,例如 <a href="https://policies.google.com/privacy" target="_blank" rel="noopener">Google 隱私權政策</a>。</p>

    <h3>4. 瀏覽器儲存</h3>
    <p>登入後,本網站會在你的瀏覽器(localStorage)存一張登入通行證和你的名字、大頭貼,讓你重新整理頁面時不用重新登入。通行證 7 天後失效;按「登出」會立即清除。本網站不使用廣告或追蹤用的 Cookie。</p>

    <h3>5. 刪除資料</h3>
    <p>你可以隨時在口袋名單中刪除自己的收藏。如果想刪除整個帳號和所有資料,請到本專案的 <a :href="githubUrl" target="_blank" rel="noopener">GitHub 頁面</a> 開一個 Issue 提出,我們會在收到後刪除。</p>

    <h3>6. 政策變更</h3>
    <p>本政策如有修改,會更新在這一頁,並修改上方的「最後更新」日期。</p>

    <p class="back"><router-link to="/">← 回到首頁</router-link></p>
  </el-card>
</template>

<style scoped>
.privacy h2 {
  margin-top: 0;
}

.privacy h3 {
  margin-top: 24px;
}

.privacy p,
.privacy li {
  line-height: 1.8;
  color: var(--el-text-color-regular);
}

.meta {
  font-size: 13px;
}

.back {
  margin-top: 32px;
}
</style>
