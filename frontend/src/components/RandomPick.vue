<script setup>
import { ref, watch } from 'vue'
import { useNearbyStore } from '../stores/nearby'
import PickCard from './PickCard.vue'

const store = useNearbyStore()

// 隨機抽一間:從「篩選後的搜尋結果」裡抽
const picked = ref(null)

function pickRandom() {
  const list = store.filteredResults
  if (list.length === 0) {
    picked.value = null
    return
  }
  // Math.random() 會得到 0~1 之間的小數,乘上數量再去掉小數,就是 0 ~ (數量-1) 的位置
  const index = Math.floor(Math.random() * list.length)
  picked.value = list[index]
}

// 重新搜尋後,舊的抽籤結果就清掉
watch(() => store.results, () => {
  picked.value = null
})
</script>

<template>
  <el-card class="block">
    <template #header>🎲 今天吃什麼?</template>
    <el-button type="success" size="large" :disabled="store.filteredResults.length === 0" @click="pickRandom">
      從搜尋結果抽一間({{ store.filteredResults.length }} 間)
    </el-button>
    <p v-if="!store.searched" class="hint">先在上面搜尋附近餐廳,才能抽籤喔</p>
    <PickCard v-if="picked" :restaurant="picked" class="pick" />
  </el-card>
</template>

<style scoped>
.block {
  margin-bottom: 24px;
}

.pick {
  margin-top: 16px;
}

.hint {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin: 12px 0 0;
}
</style>
