import { createRouter, createWebHistory } from 'vue-router'
import FavoritesView from '../views/FavoritesView.vue'
import NearbyView from '../views/NearbyView.vue'

// 網址和頁面的對應表
const routes = [
  { path: '/', component: FavoritesView },
  { path: '/nearby', component: NearbyView },
]

export default createRouter({
  history: createWebHistory(),
  routes,
})
