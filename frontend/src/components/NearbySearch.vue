<script setup>
import { ref, onMounted } from 'vue'
import { useNearbyStore } from '../stores/nearby'
import { errorMessage as toErrorMessage } from '../api/server'

const store = useNearbyStore()
const loading = ref(false)
const errorMessage = ref('')

// 一進頁面就載入搜尋次數
onMounted(refreshUsage)

// 更新搜尋次數;失敗也沒關係(例如後端沒開),只是不顯示次數
async function refreshUsage() {
  try {
    await store.loadUsage()
  } catch {
    // 不處理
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
    if (error.isAxiosError) {
      // 呼叫後端時的錯誤(例如今天次數用完、Google 失敗、伺服器還在啟動)
      errorMessage.value = toErrorMessage(error)
    } else if (error.code === 1) {
      errorMessage.value = '你拒絕了定位權限。請到瀏覽器網址列左邊的設定,允許這個網站使用位置'
    } else if (error.code === 2 || error.code === 3) {
      errorMessage.value = '目前抓不到位置,請稍後再試'
    } else {
      errorMessage.value = error.message
    }
  } finally {
    // finally:不管成功或失敗,最後都會執行
    loading.value = false
    refreshUsage()
  }
}
</script>

<template>
  <el-card class="block">
    <template #header>🔍 搜尋附近餐廳</template>
    <!-- 電腦:排成一列;手機(寬度不夠):自動換行,每個欄位各佔一整行 -->
    <div class="search-bar">
      <div class="radius-group">
        <span class="radius-label">搜尋範圍</span>
        <el-select v-model="store.radius" class="radius">
          <el-option v-for="o in radiusOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </div>
      <!-- @keyup.enter:在輸入框按 Enter 也能搜尋 -->
      <el-input
        v-model="store.searchKeyword"
        class="keyword"
        placeholder="想吃什麼?(選填,例如:火鍋、拉麵)"
        maxlength="30"
        clearable
        @keyup.enter="searchHere"
      />
      <el-button type="primary" class="search-button" :loading="loading" @click="searchHere">📍 用我的位置搜尋</el-button>
    </div>
    <p v-if="store.usage" class="usage">
      今日已搜尋 <strong>{{ store.usage.todayCount }}</strong> / {{ store.usage.dailyLimit }} 次
    </p>
    <!-- 說明拆成條列,比一大段文字好讀 -->
    <ul class="hint">
      <li>不填「想吃什麼」會列出附近各種餐廳(最多約 40 間);有填會找跟關鍵字有關的餐廳(最多 20 間)。</li>
      <li>每人每天最多搜尋 {{ store.usage ? store.usage.dailyLimit : 5 }} 次;同一個地點和範圍 24 小時內再搜、或換篩選條件,都不會用掉次數。</li>
      <li>「營業中」可能是 24 小時內搜尋當時的狀態,僅供參考。</li>
    </ul>
    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" />
  </el-card>
</template>

<style scoped>
.block {
  margin-bottom: 24px;
}

.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap; /* 寬度不夠時自動換行 */
  gap: 12px;
}

.radius-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.radius-label {
  white-space: nowrap; /* 「搜尋範圍」不要被擠成一個字一行 */
}

.radius {
  width: 140px;
}

.keyword {
  flex: 1 1 240px; /* 剩下的寬度都給輸入框 */
}

/* 手機:每個欄位各佔一整行 */
@media (max-width: 768px) {
  .radius-group,
  .keyword,
  .search-button {
    width: 100%;
    flex-basis: 100%;
  }

  .radius {
    flex: 1;
  }

  .search-button {
    margin-left: 0;
  }
}

.usage {
  margin: 12px 0 0;
}

.hint {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  line-height: 1.7;
  margin: 12px 0;
  padding-left: 18px;
}
</style>
