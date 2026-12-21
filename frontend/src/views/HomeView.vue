<script setup>
import { useNearbyStore } from '../stores/nearby'
import NearbySearch from '../components/NearbySearch.vue'
import NearbyFilter from '../components/NearbyFilter.vue'
import NearbyResults from '../components/NearbyResults.vue'
import RandomPick from '../components/RandomPick.vue'
import FavoritesView from './FavoritesView.vue'

const nearbyStore = useNearbyStore()
</script>

<template>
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

<style scoped>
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
