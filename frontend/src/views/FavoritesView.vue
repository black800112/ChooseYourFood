<script setup>
import { ref, onMounted } from 'vue'
import { useFavoritesStore } from '../stores/favorites'
import PickCard from '../components/PickCard.vue'

// 餐廳清單和新增、刪除、修改,都交給 store 處理
const store = useFavoritesStore()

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
      if (error.response) {
        errorMessage.value = error.response.data
      } else {
        errorMessage.value = '無法連線到後端'
      }
    }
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

// 隨機抽一間:從「篩選後」的清單裡抽
const picked = ref(null)

function pickRandom() {
  const list = store.filteredRestaurants
  if (list.length === 0) {
    picked.value = null
    return
  }
  // Math.random() 會得到 0~1 之間的小數,乘上數量再去掉小數,就是 0 ~ (數量-1) 的位置
  const index = Math.floor(Math.random() * list.length)
  picked.value = list[index]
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
        <el-col :span="12">
          <el-form-item label="餐廳名稱" required>
            <el-input v-model="name" placeholder="例如:阿婆麵店" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="餐廳類別" required>
            <el-input v-model="category" placeholder="例如:麵食" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="地址">
            <el-input v-model="address" placeholder="選填" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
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
    <template #header>篩選</template>
    <el-row :gutter="16">
      <el-col :span="10">
        <el-input v-model="store.keyword" placeholder="關鍵字(名稱、地址、備註)" clearable />
      </el-col>
      <el-col :span="7">
        <el-select v-model="store.filterCategory" placeholder="類別:不限" clearable>
          <el-option v-for="c in store.categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-col>
      <el-col :span="7">
        <el-select v-model="store.filterPrice" placeholder="價位:不限" clearable>
          <el-option label="$" :value="1" />
          <el-option label="$$" :value="2" />
          <el-option label="$$$" :value="3" />
          <el-option label="$$$$" :value="4" />
        </el-select>
      </el-col>
    </el-row>
  </el-card>

  <!-- 隨機抽一間 -->
  <el-card class="block">
    <template #header>今天吃什麼?</template>
    <el-button type="success" size="large" :disabled="store.filteredRestaurants.length === 0" @click="pickRandom">
      從篩選結果抽一間({{ store.filteredRestaurants.length }} 間)
    </el-button>
    <PickCard v-if="picked" :restaurant="picked" class="pick" />
  </el-card>

  <!-- 餐廳清單 -->
  <el-card class="block">
    <template #header>
      餐廳清單(顯示 {{ store.filteredRestaurants.length }} 間 / 共 {{ store.restaurants.length }} 間)
    </template>

    <el-table :data="store.filteredRestaurants" :empty-text="store.restaurants.length ? '沒有符合條件的餐廳' : '還沒有餐廳,先新增一間吧'">
      <el-table-column prop="name" label="名稱" min-width="120" />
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
          <el-button size="small" type="danger" @click="store.removeRestaurant(row.id)">刪除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.block {
  margin-bottom: 24px;
}

.pick {
  margin-top: 16px;
}

.error {
  margin-bottom: 16px;
}

.el-select {
  width: 100%;
}
</style>
