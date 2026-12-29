import axios from 'axios'

// 後端網址:上線時在 Netlify 設定 VITE_API_BASE_URL(例如 https://xxx.onrender.com/api);
// 沒設定(在自己電腦上開發)就用 localhost
// 注意:Vite 只會讀「VITE_」開頭的環境變數,而且是在 npm run build 的時候寫進檔案裡
const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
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

// 收到回應後:如果是 401(通行證過期或無效),通知畫面「要重新登入」(App.vue 會處理)
http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401 && localStorage.getItem(TOKEN_KEY)) {
      window.dispatchEvent(new Event('auth-expired'))
    }
    return Promise.reject(error)
  },
)

export default http
