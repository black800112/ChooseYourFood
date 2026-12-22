import http from './http'

// 問後端附近有哪些餐廳(後端再帶金鑰去問 Google)
// keyword 有填就是關鍵字搜尋(例如「火鍋」);空白就不傳,變成一般附近搜尋
export function searchNearby(lat, lng, radius, keyword) {
  return http.get('/nearby', { params: { lat, lng, radius, keyword: keyword || undefined } })
}

// 問後端今天、這個月已經搜尋幾次
export function getUsage() {
  return http.get('/nearby/usage')
}
