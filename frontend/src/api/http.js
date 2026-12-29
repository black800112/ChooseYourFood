import axios from 'axios'
import { API_BASE_URL, isServerUnreachable, serverStatus, wakeUpServer } from './server'

const http = axios.create({
  baseURL: API_BASE_URL,
})

// 通行證存在瀏覽器的 localStorage(關掉瀏覽器再打開也還在),這個名字是存放的位置
export const TOKEN_KEY = 'chooseyourfood-token'

// 每次送出請求前:有通行證就放進請求標頭,後端才知道是誰
http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 哪些請求可以「自動重試」:
// 讀取資料(GET)和登入,重送一次也不會造成問題;
// 新增、修改、刪除不自動重送,避免後端其實收到了、結果做了兩次(例如新增兩筆一樣的收藏)
function canRetry(config) {
  return config && !config._retried && (config.method === 'get' || config.url === '/auth/google')
}

http.interceptors.response.use(
  (response) => response,
  async (error) => {
    // 連不上後端(多半是在休眠):先等後端醒來,醒了就自動重送一次
    if (isServerUnreachable(error)) {
      serverStatus.value = 'checking'
      const awake = await wakeUpServer()
      if (awake && canRetry(error.config)) {
        error.config._retried = true
        return http(error.config)
      }
    }

    // 401(通行證過期或無效):通知畫面「要重新登入」(App.vue 會處理)
    if (error.response && error.response.status === 401 && localStorage.getItem(TOKEN_KEY)) {
      window.dispatchEvent(new Event('auth-expired'))
    }
    return Promise.reject(error)
  },
)

export default http
