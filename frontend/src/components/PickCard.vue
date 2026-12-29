<script setup>
import { computed } from 'vue'

// props:父元件(FavoritesView)把抽到的餐廳傳進來
const props = defineProps({
  restaurant: { type: Object, required: true },
})

// 有存地圖連結就用它;沒有的話,用「名稱 + 地址」產生一個 Google 地圖搜尋網址
const mapLink = computed(() => {
  const r = props.restaurant
  if (r.mapsUrl) return r.mapsUrl
  const query = `${r.name} ${r.address || ''}`.trim()
  return `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(query)}`
})
</script>

<template>
  <el-card shadow="hover" class="card">
    <div class="name">{{ restaurant.name }}</div>
    <div class="info">
      <el-tag>{{ restaurant.category }}</el-tag>
      <span v-if="restaurant.priceLevel" class="price">{{ '$'.repeat(restaurant.priceLevel) }}</span>
      <span v-if="restaurant.rating">⭐ {{ restaurant.rating }}</span>
      <el-tag v-if="restaurant.openNow === true" type="success">營業中</el-tag>
      <el-tag v-else-if="restaurant.openNow === false" type="info">休息</el-tag>
    </div>
    <p v-if="restaurant.address" class="line">📍 {{ restaurant.address }}</p>
    <p v-if="restaurant.note" class="line">📝 {{ restaurant.note }}</p>
    <el-button type="primary" tag="a" :href="mapLink" target="_blank" rel="noopener" class="map-button">
      在 Google 地圖開啟
    </el-button>
  </el-card>
</template>

<style scoped>
.card {
  border-left: 4px solid var(--el-color-success);
}

.name {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 8px;
}

.info {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.price {
  color: var(--el-color-warning);
  font-weight: 600;
}

.map-button {
  margin-top: 8px;
  text-decoration: none; /* 按鈕是用連結做的,拿掉連結預設的底線 */
}

.line {
  margin: 4px 0;
  color: var(--el-text-color-regular);
}
</style>
