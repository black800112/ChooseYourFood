<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useIsMobile } from '../composables/useIsMobile'
import { useFavoritesStore } from '../stores/favorites'
import { errorMessage as toErrorMessage } from '../api/server'

// 餐廳清單和新增、刪除、修改,都交給 store 處理
const store = useFavoritesStore()
const isMobile = useIsMobile()

// 沒有資料時顯示的文字
const emptyText = computed(() => (store.restaurants.length ? '沒有符合條件的餐廳' : '還沒有餐廳,先新增一間吧'))

// 表單輸入框只有這一頁用到,所以留在這裡
const name = ref('')
const category = ref('')
const errorMessage = ref('')
const address = ref('')
const note = ref('')
const priceLevel = ref('')
const mapsUrl = ref('')
const editingId = ref(null)

onMounted(store.loadRestaurants)

// 把輸入框清空,並回到「新增」模式
function clearForm() {
  name.value = ''
  category.value = ''
  address.value = ''
  note.value = ''
  priceLevel.value = ''
  mapsUrl.value = ''
  editingId.value = null
  errorMessage.value = ''
}

async function addRestaurant() {
  if (name.value && category.value) {
    try {
      errorMessage.value = ''
      const data = { name: name.value, category: category.value, address: address.value, note: note.value, priceLevel: priceLevel.value || null, mapsUrl: mapsUrl.value || null }
      await store.saveRestaurant(editingId.value, data)
      clearForm()
    } catch (error) {
      errorMessage.value = toErrorMessage(error)
    }
  }
}

async function removeRestaurant(r) {
  try {
    await store.removeRestaurant(r.id)
    ElMessage.success(`已刪除「${r.name}」`)
  } catch (error) {
    if (error.response && error.response.status === 404) {
      // 已經被刪掉了(例如在別的分頁刪過),重新載入清單
      ElMessage.warning(error.response.data)
      await store.loadRestaurants()
    } else {
      ElMessage.error(toErrorMessage(error))
    }
  }
  // 刪掉的剛好是正在編輯的那一筆,就把表單清空
  if (editingId.value === r.id) {
    clearForm()
  }
}

function startEdit(r) {
  editingId.value = r.id
  name.value = r.name
  category.value = r.category
  address.value = r.address
  note.value = r.note
  priceLevel.value = r.priceLevel || ''
  mapsUrl.value = r.mapsUrl || ''
}
</script>

<template>
  <!-- 新增 / 編輯表單 -->
  <el-card class="block">
    <template #header>
      {{ editingId ? '編輯餐廳' : '新增餐廳' }}
    </template>

    <el-form label-position="top">
      <el-row :gutter="16">
        <!-- 手機一欄(xs=24),電腦兩欄(sm=12) -->
        <el-col :xs="24" :sm="12">
          <el-form-item label="餐廳名稱" required>
            <el-input v-model="name" placeholder="例如:阿婆麵店" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="餐廳類別" required>
            <el-input v-model="category" placeholder="例如:麵食" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="地址">
            <el-input v-model="address" placeholder="選填" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12">
          <el-form-item label="價位">
            <el-select v-model="priceLevel" placeholder="選填" clearable>
              <el-option label="$" :value="1" />
              <el-option label="$$" :value="2" />
              <el-option label="$$$" :value="3" />
              <el-option label="$$$$" :value="4" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="Google 地圖連結">
            <el-input v-model="mapsUrl" placeholder="選填,貼上 Google 地圖的分享網址" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="備註">
            <el-input v-model="note" placeholder="選填" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" class="error" />

    <el-button type="primary" @click="addRestaurant">
      {{ editingId ? '儲存修改' : '新增餐廳' }}
    </el-button>
    <el-button v-if="editingId" @click="clearForm">取消編輯</el-button>
  </el-card>

  <!-- 篩選條件 -->
  <el-card class="block">
    <template #header>篩選我的口袋名單</template>
    <el-row :gutter="16" class="filters">
      <el-col :xs="24" :sm="10">
        <el-input v-model="store.keyword" placeholder="關鍵字(名稱、地址、備註)" clearable />
      </el-col>
      <el-col :xs="12" :sm="7">
        <el-select v-model="store.filterCategory" :empty-values="[null, undefined]">
          <template #prefix>類別</template>
          <el-option label="不限" value="" />
          <el-option v-for="c in store.categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-col>
      <el-col :xs="12" :sm="7">
        <el-select v-model="store.filterPrice" :empty-values="[null, undefined]">
          <template #prefix>價位</template>
          <el-option label="不限" value="" />
          <el-option label="$" :value="1" />
          <el-option label="$$" :value="2" />
          <el-option label="$$$" :value="3" />
          <el-option label="$$$$" :value="4" />
        </el-select>
      </el-col>
    </el-row>
  </el-card>

  <!-- 餐廳清單 -->
  <el-card class="block">
    <template #header>
      我的收藏清單(顯示 {{ store.filteredRestaurants.length }} 間 / 共 {{ store.restaurants.length }} 間)
    </template>

    <!-- 手機:一間一張卡片(表格太寬,編輯、刪除按鈕會被擠出畫面) -->
    <div v-if="isMobile" class="card-list">
      <p v-if="store.filteredRestaurants.length === 0" class="empty">{{ emptyText }}</p>
      <div v-for="row in store.filteredRestaurants" :key="row.id" class="fav-card">
        <div class="fav-top">
          <a v-if="row.mapsUrl" :href="row.mapsUrl" target="_blank" rel="noopener" class="fav-name link">{{ row.name }}</a>
          <span v-else class="fav-name">{{ row.name }}</span>
          <el-tag size="small">{{ row.category }}</el-tag>
        </div>
        <div v-if="row.priceLevel" class="price">{{ '$'.repeat(row.priceLevel) }}</div>
        <div v-if="row.address" class="fav-line">📍 {{ row.address }}</div>
        <div v-if="row.note" class="fav-line">📝 {{ row.note }}</div>
        <div class="fav-actions">
          <el-button size="small" @click="startEdit(row)">編輯</el-button>
          <el-button size="small" type="danger" @click="removeRestaurant(row)">刪除</el-button>
        </div>
      </div>
    </div>

    <!-- 電腦:表格 -->
    <el-table v-else :data="store.filteredRestaurants" :empty-text="emptyText">
      <el-table-column label="名稱" min-width="120">
        <template #default="{ row }">
          <el-link v-if="row.mapsUrl" :href="row.mapsUrl" target="_blank" type="primary">{{ row.name }}</el-link>
          <span v-else>{{ row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column label="類別" width="110">
        <template #default="{ row }">
          <el-tag>{{ row.category }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="價位" width="80">
        <template #default="{ row }">
          {{ row.priceLevel ? '$'.repeat(row.priceLevel) : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" min-width="160" />
      <el-table-column prop="note" label="備註" min-width="120" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="startEdit(row)">編輯</el-button>
          <el-button size="small" type="danger" @click="removeRestaurant(row)">刪除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.block {
  margin-bottom: 24px;
}

.error {
  margin-bottom: 16px;
}

.el-select {
  width: 100%;
}

.filters {
  row-gap: 12px;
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

.fav-card {
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  padding: 12px;
}

.fav-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.fav-name {
  font-size: 16px;
  font-weight: 600;
}

.fav-name.link {
  color: var(--el-color-primary);
  text-decoration: none;
}

.price {
  color: var(--el-color-warning);
  font-weight: 600;
  margin-top: 4px;
}

.fav-line {
  font-size: 13px;
  color: var(--el-text-color-regular);
  margin: 4px 0;
}

.fav-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}
</style>
