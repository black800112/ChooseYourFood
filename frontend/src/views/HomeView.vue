<script setup>
import { useNearbyStore } from '../stores/nearby'
import { useAuthStore } from '../stores/auth'
import GoogleLoginButton from '../components/GoogleLoginButton.vue'
import NearbySearch from '../components/NearbySearch.vue'
import NearbyFilter from '../components/NearbyFilter.vue'
import NearbyResults from '../components/NearbyResults.vue'
import RandomPick from '../components/RandomPick.vue'
import FavoritesView from './FavoritesView.vue'

const nearbyStore = useNearbyStore()
const auth = useAuthStore()
</script>

<template>
  <!-- 還沒登入:只顯示登入說明和 Google 登入按鈕 -->
  <el-card v-if="!auth.isLoggedIn" class="welcome">
    <h2>歡迎使用食物挑選器 🍜</h2>
    <p class="intro">不知道今天吃什麼?交給食物挑選器幫你決定!</p>
    <ul class="features">
      <li><span class="icon">🔍</span><div><strong>搜尋附近餐廳</strong><br />用目前位置找 500 公尺～5 公里內的餐廳,也可以輸入想吃的東西</div></li>
      <li><span class="icon">🎲</span><div><strong>今天吃什麼</strong><br />篩選類別、價位後,從搜尋結果隨機抽一間</div></li>
      <li><span class="icon">⭐</span><div><strong>我的口袋名單</strong><br />收藏喜歡的店,只有你自己看得到</div></li>
    </ul>
    <p class="login-hint">用 Google 帳號登入就能開始使用:</p>
    <div class="login-button">
      <GoogleLoginButton />
    </div>
  </el-card>

  <!-- 已登入:顯示全部功能。用 template 包起來,v-else 才能一次控制底下全部 -->
  <template v-else>
  <!-- 1. 搜尋附近餐廳 -->
  <NearbySearch />

  <!-- 2. 搜尋結果:餐廳清單(搜尋過才出現) -->
  <section v-if="nearbyStore.searched" class="section">
    <h2 class="section-title">📋 搜尋結果:餐廳清單</h2>
    <!-- 3. 篩選搜尋結果 -->
    <NearbyFilter />
    <!-- 4. 搜尋結果 -->
    <NearbyResults />
  </section>

  <!-- 5. 今天吃什麼(從搜尋結果裡挑) -->
  <RandomPick />

  <!-- 6. 我的口袋名單(裡面依序是:新增表單、7. 篩選、8. 餐廳清單) -->
  <section class="section">
    <h2 class="section-title">⭐ 我的口袋名單</h2>
    <FavoritesView />
  </section>
  </template>
</template>

<style scoped>
.welcome h2 {
  margin-top: 0;
}

.welcome .intro {
  color: var(--el-text-color-regular);
}

.features {
  list-style: none;
  padding: 0;
  margin: 20px 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.features li {
  display: flex;
  gap: 12px;
  line-height: 1.6;
  color: var(--el-text-color-regular);
}

.features .icon {
  font-size: 24px;
}

.features strong {
  color: var(--el-text-color-primary);
}

.login-hint {
  margin-bottom: 8px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.login-button {
  max-width: 320px;
}

.section {
  margin-top: 16px;
  padding-top: 24px;
  border-top: 1px solid var(--el-border-color);
}

.section-title {
  font-size: 20px;
  margin: 0 0 16px;
}
</style>
