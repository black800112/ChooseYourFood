import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginWithGoogle as loginApi, getMe } from '../api/auth'
import { TOKEN_KEY } from '../api/http'
import { useFavoritesStore } from './favorites'
import { useNearbyStore } from './nearby'

const USER_KEY = 'chooseyourfood-user'

// 登入狀態:通行證(token)和使用者資料(名字、Email、大頭貼)。
// 都存一份在 localStorage,重新整理頁面也不用重新登入(通行證 7 天後過期)
export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref(JSON.parse(localStorage.getItem(USER_KEY) || 'null'))
  const isLoggedIn = computed(() => !!token.value)

  // credential:Google 給的證明。交給後端檢查,換回我們網站的通行證
  async function loginWithGoogle(credential) {
    const res = await loginApi(credential)
    token.value = res.data.token
    user.value = res.data.user
    localStorage.setItem(TOKEN_KEY, token.value)
    localStorage.setItem(USER_KEY, JSON.stringify(user.value))
  }

  // 重新整理頁面時,確認通行證還有效,順便更新名字、大頭貼(無效的話 http.js 會通知重新登入)
  async function refreshUser() {
    if (!token.value) return
    const res = await getMe()
    user.value = res.data
    localStorage.setItem(USER_KEY, JSON.stringify(user.value))
  }

  // 登出:清掉通行證和畫面上的資料(避免下一個登入的人看到上一個人的搜尋結果、口袋名單)
  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    useFavoritesStore().reset()
    useNearbyStore().reset()
    // 讓 Google 下次不要自動用同一個帳號登入
    if (window.google?.accounts?.id) {
      window.google.accounts.id.disableAutoSelect()
    }
  }

  return { token, user, isLoggedIn, loginWithGoogle, refreshUser, logout }
})
