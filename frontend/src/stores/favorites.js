import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getFavorites, deleteFavorite, createFavorite, updateFavorite } from '../api/favorites'

// 餐廳清單放在這裡,每一頁都可以拿到同一份資料
export const useFavoritesStore = defineStore('favorites', () => {
  const restaurants = ref([])

  // 篩選條件(空字串代表「不限」)
  const filterCategory = ref('')
  const filterPrice = ref('')
  const keyword = ref('')

  // 從清單裡整理出所有出現過的類別,給「類別」下拉選單用(重複的只留一個)
  const categories = computed(() => [...new Set(restaurants.value.map((r) => r.category))])

  // 篩選後的清單:三個條件都要符合才留下(沒選的條件就當作「不限」)
  const filteredRestaurants = computed(() => {
    const kw = (keyword.value || '').trim().toLowerCase()

    return restaurants.value.filter((r) => {
      const matchCategory = !filterCategory.value || r.category === filterCategory.value
      const matchPrice = !filterPrice.value || r.priceLevel === filterPrice.value
      const text = `${r.name} ${r.address || ''} ${r.note || ''}`.toLowerCase()
      const matchKeyword = !kw || text.includes(kw)
      return matchCategory && matchPrice && matchKeyword
    })
  })

  async function loadRestaurants() {
    const res = await getFavorites()
    restaurants.value = res.data
  }

  async function removeRestaurant(id) {
    await deleteFavorite(id)
    await loadRestaurants()
  }

  // 有 id 就是修改,沒有 id 就是新增
  async function saveRestaurant(id, data) {
    if (id) {
      await updateFavorite(id, data)
    } else {
      await createFavorite(data)
    }
    await loadRestaurants()
  }

  // 登出時清空(換人登入時不會看到上一個人的資料)
  function reset() {
    restaurants.value = []
    filterCategory.value = ''
    filterPrice.value = ''
    keyword.value = ''
  }

  return {
    reset,
    restaurants, filterCategory, filterPrice, keyword, categories, filteredRestaurants,
    loadRestaurants, removeRestaurant, saveRestaurant,
  }
})
