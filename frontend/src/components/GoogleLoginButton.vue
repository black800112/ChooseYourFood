<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { errorMessage } from '../api/server'

// Google OAuth 用戶端 ID:不是機密,可以放在前端
const CLIENT_ID =
  import.meta.env.VITE_GOOGLE_CLIENT_ID || '796738058939-kabua9a6hb6i9952bg75p4nrre0p4qc3.apps.googleusercontent.com'

const auth = useAuthStore()
const buttonEl = ref(null) // Google 會把按鈕畫在這個 div 裡
const loadFailed = ref(false)

// index.html 裡的 Google 程式是「非同步」載入的,可能還沒載完:每 0.1 秒檢查一次,最多等 10 秒
function waitForGoogle() {
  return new Promise((resolve, reject) => {
    let tries = 0
    const timer = setInterval(() => {
      if (window.google?.accounts?.id) {
        clearInterval(timer)
        resolve(window.google)
      } else if (++tries > 100) {
        clearInterval(timer)
        reject(new Error('Google 登入載入失敗'))
      }
    }, 100)
  })
}

// 使用者在 Google 視窗選好帳號後,Google 會呼叫這個函式,並給我們一張證明(credential)
async function onGoogleCredential(response) {
  try {
    await auth.loginWithGoogle(response.credential)
    ElMessage.success(`歡迎,${auth.user.name}`)
  } catch (error) {
    ElMessage.error(errorMessage(error))
  }
}

onMounted(async () => {
  try {
    const google = await waitForGoogle()
    google.accounts.id.initialize({ client_id: CLIENT_ID, callback: onGoogleCredential })
    google.accounts.id.renderButton(buttonEl.value, {
      theme: 'outline',
      size: 'large',
      text: 'signin_with', // 按鈕文字:「使用 Google 帳戶登入」
      locale: 'zh-TW',
    })
  } catch {
    loadFailed.value = true
  }
})
</script>

<template>
  <div ref="buttonEl"></div>
  <p v-if="loadFailed" class="error">Google 登入按鈕載入失敗,請重新整理頁面</p>
</template>

<style scoped>
.error {
  color: var(--el-color-danger);
  font-size: 13px;
}
</style>
