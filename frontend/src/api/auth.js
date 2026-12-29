import http from './http'

// 用 Google 給的證明(credential)跟後端換我們網站的通行證
export function loginWithGoogle(credential) {
  return http.post('/auth/google', { credential })
}

// 問後端「我是誰」(用來確認存在瀏覽器裡的通行證還有效)
export function getMe() {
  return http.get('/auth/me')
}
