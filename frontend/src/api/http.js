import axios from 'axios'

// 後端網址:上線時在 Netlify 設定 VITE_API_BASE_URL(例如 https://xxx.onrender.com/api);
// 沒設定(在自己電腦上開發)就用 localhost
// 注意:Vite 只會讀「VITE_」開頭的環境變數,而且是在 npm run build 的時候寫進檔案裡
const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
})

export default http
