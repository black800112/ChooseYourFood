<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useNearbyStore } from '../stores/nearby'
import { useFavoritesStore } from '../stores/favorites'
import { useIsMobile } from '../composables/useIsMobile'
import { errorMessage } from '../api/server'

const store = useNearbyStore()
const favoritesStore = useFavoritesStore()
const isMobile = useIsMobile()

// 沒有資料時顯示的文字
const emptyText = computed(() => (store.results.length ? '沒有符合條件的餐廳' : '附近找不到餐廳,試試把範圍調大'))

// 電話號碼去掉空格,變成撥號連結(例如 tel:0227200001)
const telLink = (phone) => `tel:${phone.replace(/\s/g, '')}`

// 先載入口袋名單,才知道哪些餐廳已經收藏過
onMounted(favoritesStore.loadRestaurants)

// 已收藏的 Google 地點 id(Set 查詢很快,用 has() 判斷有沒有)
const savedPlaceIds = computed(() => new Set(favoritesStore.restaurants.map((r) => r.googlePlaceId).filter(Boolean)))

// 正在收藏中的那一間(讓按鈕顯示轉圈圈,避免連按兩次)
const savingId = ref(null)

async function addToFavorites(place) {
  savingId.value = place.placeId
  try {
    const data = {
      name: place.name.slice(0, 100),
      category: (place.category || '餐廳').slice(0, 30),
      address: place.address,
      priceLevel: place.priceLevel,
      googlePlaceId: place.placeId,
      mapsUrl: place.mapsUrl,
      note: '',
    }
    await favoritesStore.saveRestaurant(null, data)
    ElMessage.success(`已把「${place.name}」加入口袋名單`)
  } catch (error) {
    if (error.response && error.response.status === 409) {
      ElMessage.warning('這間已經在口袋名單裡了')
      await favoritesStore.loadRestaurants()
    } else {
      ElMessage.error(errorMessage(error))
    }
  } finally {
    savingId.value = null
  }
}
</script>

<template>
  <el-card class="block">
    <template #header>
      搜尋結果(顯示 {{ store.filteredResults.length }} 間 / 共 {{ store.results.length }} 間)
    </template>

    <!-- 手機:表格太寬放不下,改成一間一張卡片 -->
    <div v-if="isMobile" class="card-list">
      <p v-if="store.filteredResults.length === 0" class="empty">{{ emptyText }}</p>
      <div v-for="row in store.filteredResults" :key="row.placeId" class="place-card">
        <div class="place-top">
          <a v-if="row.mapsUrl" :href="row.mapsUrl" target="_blank" rel="noopener" class="place-name">{{ row.name }}</a>
          <span v-else class="place-name">{{ row.name }}</span>
          <el-tag v-if="row.category" size="small">{{ row.category }}</el-tag>
        </div>
        <div class="place-meta">
          <span v-if="row.rating">⭐ {{ row.rating }} <small class="count">({{ row.ratingCount }})</small></span>
          <span v-if="row.priceLevel" class="price">{{ '$'.repeat(row.priceLevel) }}</span>
          <el-tag v-if="row.openNow === true" type="success" size="small">營業中</el-tag>
          <el-tag v-else-if="row.openNow === false" type="info" size="small">休息</el-tag>
        </div>
        <div v-if="row.address" class="place-line">📍 {{ row.address }}</div>
        <div v-if="row.phone" class="place-line">
          📞 <a :href="telLink(row.phone)">{{ row.phone }}</a>
        </div>
        <div class="place-actions">
          <el-button v-if="savedPlaceIds.has(row.placeId)" size="small" disabled>已收藏</el-button>
          <el-button v-else size="small" type="warning" :loading="savingId === row.placeId" @click="addToFavorites(row)">
            ⭐ 收藏
          </el-button>
          <el-button v-if="row.mapsUrl" size="small" tag="a" :href="row.mapsUrl" target="_blank" rel="noopener" class="link-button">
            🗺️ 地圖
          </el-button>
        </div>
      </div>
    </div>

    <!-- 電腦:表格。店名直接連到 Google 地圖(省下一個「地圖」欄位,表格才不會太寬) -->
    <el-table v-else :data="store.filteredResults" :empty-text="emptyText">
      <el-table-column label="名稱" min-width="150">
        <template #default="{ row }">
          <el-link v-if="row.mapsUrl" :href="row.mapsUrl" target="_blank" type="primary">{{ row.name }}</el-link>
          <span v-else>{{ row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column label="類別" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.category">{{ row.category }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="評分" width="115">
        <template #default="{ row }">
          <span v-if="row.rating">⭐ {{ row.rating }} <small class="count">({{ row.ratingCount }})</small></span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="價位" width="65">
        <template #default="{ row }">
          {{ row.priceLevel ? '$'.repeat(row.priceLevel) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="營業" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.openNow === true" type="success">營業中</el-tag>
          <el-tag v-else-if="row.openNow === false" type="info">休息</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="電話" width="125">
        <template #default="{ row }">
          <!-- tel: 連結:用手機點會直接撥號 -->
          <el-link v-if="row.phone" :href="telLink(row.phone)" type="primary">{{ row.phone }}</el-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" min-width="170" />
      <el-table-column label="收藏" width="90" fixed="right">
        <template #default="{ row }">
          <el-button v-if="savedPlaceIds.has(row.placeId)" size="small" disabled>已收藏</el-button>
          <el-button v-else size="small" type="warning" :loading="savingId === row.placeId" @click="addToFavorites(row)">
            收藏
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <p class="hint">點店名可以在 Google 地圖開啟。資料來源:Google 地圖</p>
  </el-card>
</template>

<style scoped>
.block {
  margin-bottom: 24px;
}

.hint {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin: 12px 0 0;
}

.count {
  color: var(--el-text-color-secondary);
}

/* ---------- 手機卡片 ---------- */
.card-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.empty {
  text-align: center;
  color: var(--el-text-color-secondary);
}

.place-card {
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  padding: 12px;
}

.place-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.place-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  text-decoration: none;
}

a.place-name {
  color: var(--el-color-primary);
}

.place-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin: 6px 0;
  font-size: 14px;
}

.price {
  color: var(--el-color-warning);
  font-weight: 600;
}

.place-line {
  font-size: 13px;
  color: var(--el-text-color-regular);
  margin: 4px 0;
}

.place-line a {
  color: var(--el-color-primary);
}

.place-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.link-button {
  text-decoration: none;
}
</style>
