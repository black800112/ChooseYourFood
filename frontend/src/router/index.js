import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import PrivacyView from '../views/PrivacyView.vue'

// 網址和頁面的對應表:目前搜尋和名單都在首頁
const routes = [
  { path: '/', component: HomeView },
  // 舊的 /nearby 網址自動導回首頁
  { path: '/nearby', redirect: '/' },
  // 隱私權政策(不用登入就能看)
  { path: '/privacy', component: PrivacyView },
]

export default createRouter({
  history: createWebHistory(),
  routes,
})
