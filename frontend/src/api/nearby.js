import http from './http'

// 問後端附近有哪些餐廳(後端再帶金鑰去問 Google)
export function searchNearby(lat, lng, radius) {
  return http.get('/nearby', { params: { lat, lng, radius } })
}
