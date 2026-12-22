<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useNearbyStore } from '../stores/nearby'
import { useFavoritesStore } from '../stores/favorites'

const store = useNearbyStore()
const favoritesStore = useFavoritesStore()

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
    } else if (error.response) {
      ElMessage.error(error.response.data)
    } else {
      ElMessage.error('無法連線到後端')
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

    <el-table :data="store.filteredResults" :empty-text="store.results.length ? '沒有符合條件的餐廳' : '附近找不到餐廳,試試把範圍調大'">
      <el-table-column prop="name" label="名稱" min-width="150" />
      <el-table-column label="類別" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.category">{{ row.category }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="評分" width="120">
        <template #default="{ row }">
          <span v-if="row.rating">⭐ {{ row.rating }} <small class="count">({{ row.ratingCount }})</small></span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="價位" width="70">
        <template #default="{ row }">
          {{ row.priceLevel ? '$'.repeat(row.priceLevel) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="營業" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.openNow === true" type="success">營業中</el-tag>
          <el-tag v-else-if="row.openNow === false" type="info">休息</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="電話" width="130">
        <template #default="{ row }">
          <!-- tel: 連結:用手機點會直接撥號 -->
          <el-link v-if="row.phone" :href="`tel:${row.phone.replace(/\s/g, '')}`" type="primary">{{ row.phone }}</el-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" min-width="180" />
      <el-table-column label="收藏" width="100">
        <template #default="{ row }">
          <el-button v-if="savedPlaceIds.has(row.placeId)" size="small" disabled>已收藏</el-button>
          <el-button v-else size="small" type="warning" :loading="savingId === row.placeId" @click="addToFavorites(row)">
            收藏
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="地圖" width="80">
        <template #default="{ row }">
          <el-link v-if="row.mapsUrl" :href="row.mapsUrl" target="_blank" type="primary">開啟</el-link>
        </template>
      </el-table-column>
    </el-table>
    <!-- Google 規定:沒有顯示地圖時,要標示資料來自 Google 地圖 -->
    <p class="hint">資料來源:Google 地圖</p>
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
</style>
