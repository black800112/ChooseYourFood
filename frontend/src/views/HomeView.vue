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
    <p>不知道今天吃什麼?搜尋附近的餐廳、篩選,再隨機抽一間。</p>
    <p>請先用 Google 帳號登入,就能搜尋附近餐廳,並建立只有你看得到的口袋名單。</p>
    <GoogleLoginButton />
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

.welcome p {
  color: var(--el-text-color-regular);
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
