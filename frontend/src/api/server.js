import axios from 'axios'
import { ref } from 'vue'

// 後端網址:上線時在 Netlify 設定 VITE_API_BASE_URL(例如 https://xxx.onrender.com/api);
// 沒設定(在自己電腦上開發)就用 localhost
// 注意:Vite 只會讀「VITE_」開頭的環境變數,而且是在 npm run build 的時候寫進檔案裡
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

// 連不上後端時顯示的訊息
export const SERVER_UNREACHABLE_MESSAGE = '伺服器正在啟動中(約 1～2 分鐘),請稍後再試'

// 後端狀態:checking 檢查中 / waking 正在啟動(超過 2 秒還沒回應)/ ready 可以用 / down 等太久還是連不上
// 用 ref 包起來,App.vue 才能根據它顯示或隱藏「伺服器啟動中」的提示
export const serverStatus = ref('checking')

const PING_TIMEOUT_MS = 10_000 // 每次問「醒了沒」最多等 10 秒
const RETRY_DELAY_MS = 3_000 // 沒回應的話,隔 3 秒再問
const MAX_WAIT_MS = 3 * 60_000 // 最多等 3 分鐘
const SHOW_HINT_AFTER_MS = 2_000 // 超過 2 秒才顯示提示(後端本來就醒著時,不會閃一下提示)

let wakingPromise = null // 正在叫醒中的話,大家共用同一個,不會同時發很多個請求

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

// 叫醒後端:一直呼叫 /api/health,直到後端回應(成功回傳 true),或等超過 3 分鐘(回傳 false)
// 這裡用 axios 本身,不用 http.js,避免 http.js 的「自動重試」又呼叫這裡,繞圈圈
export function wakeUpServer() {
  if (serverStatus.value === 'ready') return Promise.resolve(true)
  if (wakingPromise) return wakingPromise

  wakingPromise = (async () => {
    serverStatus.value = 'checking'
    const hintTimer = setTimeout(() => {
      if (serverStatus.value === 'checking') serverStatus.value = 'waking'
    }, SHOW_HINT_AFTER_MS)

    const deadline = Date.now() + MAX_WAIT_MS
    try {
      while (Date.now() < deadline) {
        try {
          await axios.get(`${API_BASE_URL}/health`, { timeout: PING_TIMEOUT_MS })
          serverStatus.value = 'ready'
          return true
        } catch {
          await sleep(RETRY_DELAY_MS)
        }
      }
      serverStatus.value = 'down'
      return false
    } finally {
      clearTimeout(hintTimer)
      wakingPromise = null
    }
  })()
  return wakingPromise
}

// 是不是「連不上後端」的錯誤:
// 完全沒收到回應(網路錯誤),或收到 502/503/504(Render 在後端還沒醒時會回這些)
export function isServerUnreachable(error) {
  return !error.response || [502, 503, 504].includes(error.response.status)
}

// 把錯誤轉成要顯示給使用者的文字:連不上就顯示「伺服器啟動中」,否則顯示後端回傳的訊息
export function errorMessage(error) {
  if (isServerUnreachable(error)) return SERVER_UNREACHABLE_MESSAGE
  return typeof error.response.data === 'string' && error.response.data ? error.response.data : '發生錯誤,請稍後再試'
}
