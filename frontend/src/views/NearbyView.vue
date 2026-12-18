<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useNearbyStore } from '../stores/nearby'
import { useFavoritesStore } from '../stores/favorites'

const store = useNearbyStore()
const favoritesStore = useFavoritesStore()
const loading = ref(false)
const errorMessage = ref('')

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

// 半徑選項(公尺)
const radiusOptions = [
  { label: '500 公尺', value: 500 },
  { label: '1 公里', value: 1000 },
  { label: '2 公里', value: 2000 },
  { label: '3 公里', value: 3000 },
  { label: '5 公里', value: 5000 },
]

// 跟瀏覽器要目前位置。瀏覽器原本的寫法是「成功時呼叫這個函式、失敗時呼叫那個函式」,
// 這裡包成 Promise,就可以跟 axios 一樣用 await
function getPosition() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('這個瀏覽器不支援定位'))
      return
    }
    navigator.geolocation.getCurrentPosition(resolve, reject, { timeout: 10000 })
  })
}

async function searchHere() {
  loading.value = true
  errorMessage.value = ''
  try {
    const position = await getPosition()
    await store.search(position.coords.latitude, position.coords.longitude)
  } catch (error) {
    if (error.response) {
      // 後端回的錯誤(例如今天次數用完、Google 失敗)
      errorMessage.value = error.response.data
    } else if (error.code === 1) {
      errorMessage.value = '你拒絕了定位權限。請到瀏覽器網址列左邊的設定,允許這個網站使用位置'
    } else if (error.code === 2 || error.code === 3) {
      errorMessage.value = '目前抓不到位置,請稍後再試'
    } else if (error.message === 'Network Error') {
      errorMessage.value = '無法連線到後端'
    } else {
      errorMessage.value = error.message
    }
  } finally {
    // finally:不管成功或失敗,最後都會執行
    loading.value = false
  }
}
</script>

<template>
  <!-- 搜尋 -->
  <el-card class="block">
    <template #header>附近搜尋</template>
    <div class="search-bar">
      <span>搜尋範圍</span>
      <el-select v-model="store.radius" class="radius">
        <el-option v-for="o in radiusOptions" :key="o.value" :label="o.label" :value="o.value" />
      </el-select>
      <el-button type="primary" :loading="loading" @click="searchHere">用我的位置搜尋</el-button>
    </div>
    <p class="hint">每天最多搜尋 30 次;換篩選條件不會用掉次數。</p>
    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" />
  </el-card>

  <!-- 篩選 + 結果 -->
  <el-card v-if="store.searched" class="block">
    <template #header>
      搜尋結果(顯示 {{ store.filteredResults.length }} 間 / 共 {{ store.results.length }} 間)
    </template>

    <el-row :gutter="16" class="filters">
      <el-col :span="10">
        <el-input v-model="store.keyword" placeholder="關鍵字(名稱、地址)" clearable />
      </el-col>
      <el-col :span="8">
        <el-select v-model="store.filterCategory" placeholder="類別:不限" clearable>
          <el-option v-for="c in store.categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-col>
      <el-col :span="6">
        <el-checkbox v-model="store.openNowOnly">只看營業中</el-checkbox>
      </el-col>
    </el-row>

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

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

.radius {
  width: 140px;
}

.hint {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin: 12px 0;
}

.filters {
  margin-bottom: 16px;
}

.filters .el-select {
  width: 100%;
}

.count {
  color: var(--el-text-color-secondary);
}
</style>
