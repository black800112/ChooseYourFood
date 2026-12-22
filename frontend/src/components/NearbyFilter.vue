<script setup>
import { useNearbyStore } from '../stores/nearby'

// 篩選條件存在 store 裡,下面的搜尋清單會跟著變
const store = useNearbyStore()
</script>

<template>
  <el-card class="block">
    <template #header>篩選搜尋結果</template>
    <el-row :gutter="16">
      <el-col :span="7">
        <el-input v-model="store.keyword" placeholder="關鍵字(名稱、地址)" clearable />
      </el-col>
      <el-col :span="5">
        <el-select v-model="store.filterCategory" :empty-values="[null, undefined]">
          <template #prefix>類別</template>
          <el-option label="不限" value="" />
          <el-option v-for="c in store.categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-col>
      <el-col :span="5">
        <el-select v-model="store.filterPrice" :empty-values="[null, undefined]">
          <template #prefix>價位</template>
          <el-option label="不限" value="" />
          <el-option label="$" :value="1" />
          <el-option label="$$" :value="2" />
          <el-option label="$$$" :value="3" />
          <el-option label="$$$$" :value="4" />
        </el-select>
      </el-col>
      <el-col :span="7" class="center">
        <el-checkbox v-model="store.openNowOnly">只看營業中</el-checkbox>
        <el-checkbox v-model="store.hasPhoneOnly">只看有電話的店</el-checkbox>
      </el-col>
    </el-row>
  </el-card>
</template>

<style scoped>
.block {
  margin-bottom: 24px;
}

.el-select {
  width: 100%;
}

.center {
  display: flex;
  align-items: center;
}
</style>
