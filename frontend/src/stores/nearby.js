import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { searchNearby } from '../api/nearby'

// 搜尋結果存在這裡:換頁再回來還在,換篩選條件也不用重新問 Google(省錢)
export const useNearbyStore = defineStore('nearby', () => {
  const results = ref([])
  const radius = ref(2000)
  const searched = ref(false)

  // 篩選條件
  const keyword = ref('')
  const filterCategory = ref('')
  const openNowOnly = ref(false)

  const categories = computed(() => [...new Set(results.value.map((p) => p.category).filter(Boolean))])

  const filteredResults = computed(() => {
    const kw = (keyword.value || '').trim().toLowerCase()
    return results.value.filter((p) => {
      const matchCategory = !filterCategory.value || p.category === filterCategory.value
      const matchOpen = !openNowOnly.value || p.openNow === true
      const text = `${p.name} ${p.address || ''}`.toLowerCase()
      const matchKeyword = !kw || text.includes(kw)
      return matchCategory && matchOpen && matchKeyword
    })
  })

  async function search(lat, lng) {
    const res = await searchNearby(lat, lng, radius.value)
    results.value = res.data
    searched.value = true
  }

  return { results, radius, searched, keyword, filterCategory, openNowOnly, categories, filteredResults, search }
})
