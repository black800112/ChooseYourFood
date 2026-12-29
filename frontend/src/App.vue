<script setup>
import { onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()

// 通行證過期或無效(後端回 401)時,http.js 會發出 auth-expired:登出並提醒重新登入
function onAuthExpired() {
  auth.logout()
  ElMessage.warning('登入已過期,請重新登入')
}

onMounted(() => {
  window.addEventListener('auth-expired', onAuthExpired)
  // 重新整理頁面時,確認通行證還有效(失敗就由上面的 auth-expired 處理)
  auth.refreshUser().catch(() => {})
})

onUnmounted(() => {
  window.removeEventListener('auth-expired', onAuthExpired)
})

function logout() {
  auth.logout()
  ElMessage.success('已登出')
}
</script>

<template>
  <div class="page">
    <header class="header">
      <h1 class="title">食物挑選器</h1>
      <!-- 已登入:右上角顯示大頭貼、名字、登出 -->
      <div v-if="auth.isLoggedIn && auth.user" class="user">
        <!-- referrerpolicy="no-referrer":Google 的大頭貼網址有時候要這樣設才顯示得出來 -->
        <img v-if="auth.user.pictureUrl" :src="auth.user.pictureUrl" class="avatar" referrerpolicy="no-referrer" alt="" />
        <span>{{ auth.user.name }}</span>
        <el-button size="small" @click="logout">登出</el-button>
      </div>
    </header>

    <!-- 依照網址,在這裡顯示對應的頁面 -->
    <router-view />

    <footer class="footer">
      <router-link to="/privacy">隱私權政策</router-link>
    </footer>
  </div>
</template>

<style scoped>
.page {
  max-width: 960px;
  margin: 0 auto;
  padding: 32px 16px;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.title {
  margin: 0;
  font-size: 28px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.footer {
  margin-top: 48px;
  text-align: center;
  font-size: 13px;
}

.footer a {
  color: var(--el-text-color-secondary);
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}
</style>
