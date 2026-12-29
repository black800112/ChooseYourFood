<script setup>
import { useNearbyStore } from '../stores/nearby'

// 篩選條件存在 store 裡,下面的搜尋清單會跟著變
const store = useNearbyStore()
</script>

<template>
  <el-card class="block">
    <template #header>篩選搜尋結果</template>
    <!-- xs:手機時佔幾格(一列 24 格);sm:平板以上佔幾格。手機上關鍵字和勾選框各一整行,類別、價位各半行 -->
    <el-row :gutter="16" class="filters">
      <el-col :xs="24" :sm="7">
        <el-input v-model="store.keyword" placeholder="關鍵字(名稱、地址)" clearable />
      </el-col>
      <el-col :xs="12" :sm="5">
        <el-select v-model="store.filterCategory" :empty-values="[null, undefined]">
          <template #prefix>類別</template>
          <el-option label="不限" value="" />
          <el-option v-for="c in store.categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-col>
      <el-col :xs="12" :sm="5">
        <el-select v-model="store.filterPrice" :empty-values="[null, undefined]">
          <template #prefix>價位</template>
          <el-option label="不限" value="" />
          <el-option label="$" :value="1" />
          <el-option label="$$" :value="2" />
          <el-option label="$$$" :value="3" />
          <el-option label="$$$$" :value="4" />
        </el-select>
      </el-col>
      <el-col :xs="24" :sm="7" class="center">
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

.filters {
  row-gap: 12px; /* 換行時,上下兩列之間留空隙 */
}

.center {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}
</style>
