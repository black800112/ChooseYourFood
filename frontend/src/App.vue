<script setup>
import { useRoute } from 'vue-router'

// 拿到目前網址,讓選單知道要把哪一個項目標成「選中」
const route = useRoute()
</script>

<template>
  <div class="page">
    <h1 class="title">食物挑選器</h1>

    <!-- 上方選單:router 讓點選項目時切換網址 -->
    <el-menu mode="horizontal" router :default-active="route.path" class="menu">
      <el-menu-item index="/">我的名單</el-menu-item>
      <el-menu-item index="/nearby">附近搜尋</el-menu-item>
    </el-menu>

    <!-- 依照網址,在這裡顯示對應的頁面 -->
    <router-view />
  </div>
</template>

<style scoped>
.page {
  max-width: 960px;
  margin: 0 auto;
  padding: 32px 16px;
}

.title {
  margin: 0 0 16px;
  font-size: 28px;
}

.menu {
  margin-bottom: 24px;
  background: transparent;
}
</style>
