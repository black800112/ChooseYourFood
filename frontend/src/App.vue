<template>
  <div class="page">
    <h1 class="title">食物挑選器</h1>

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
  margin: 0 0 24px;
  font-size: 28px;
}
</style>
