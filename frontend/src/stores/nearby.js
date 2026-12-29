import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { searchNearby, getUsage } from '../api/nearby'

// 搜尋結果存在這裡:換頁再回來還在,換篩選條件也不用重新問 Google(省錢)
export const useNearbyStore = defineStore('nearby', () => {
  const results = ref([])
  const radius = ref(2000)
  const searchKeyword = ref('') // 想吃什麼(選填),例如「火鍋」;跟下面篩選用的 keyword 不一樣
  const searched = ref(false)
  const usage = ref(null) // 搜尋次數,例如 { todayCount: 3, dailyLimit: 50, monthCount: 12, monthlyLimit: 950 }

  // 篩選條件
  const keyword = ref('')
  const filterCategory = ref('')
  const filterPrice = ref('')
  const openNowOnly = ref(false)
  const hasPhoneOnly = ref(false) // 只看有電話的店(預設不勾,沒電話的小店也會顯示)

  const categories = computed(() => {
    const list = [...new Set(results.value.map((p) => p.category).filter(Boolean))]
    // 照中文排序,「其他」放最後
    return list.sort((a, b) => (a === '其他') - (b === '其他') || a.localeCompare(b, 'zh-Hant'))
  })

  const filteredResults = computed(() => {
    const kw = (keyword.value || '').trim().toLowerCase()
    return results.value.filter((p) => {
      const matchCategory = !filterCategory.value || p.category === filterCategory.value
      const matchPrice = !filterPrice.value || p.priceLevel === filterPrice.value
      const matchOpen = !openNowOnly.value || p.openNow === true
      const matchPhone = !hasPhoneOnly.value || !!p.phone
      const text = `${p.name} ${p.address || ''}`.toLowerCase()
      const matchKeyword = !kw || text.includes(kw)
      return matchCategory && matchPrice && matchOpen && matchPhone && matchKeyword
    })
  })

  async function search(lat, lng) {
    const res = await searchNearby(lat, lng, radius.value, searchKeyword.value.trim())
    results.value = res.data
    searched.value = true
  }

  // 登出時清空(換人登入時不會看到上一個人的搜尋結果)
  function reset() {
    results.value = []
    searched.value = false
    usage.value = null
    searchKeyword.value = ''
    keyword.value = ''
    filterCategory.value = ''
    filterPrice.value = ''
    openNowOnly.value = false
    hasPhoneOnly.value = false
  }

  async function loadUsage() {
    const res = await getUsage()
    usage.value = res.data
  }

  return { reset, usage, loadUsage, results, radius, searchKeyword, searched, keyword, filterCategory, filterPrice, openNowOnly, hasPhoneOnly, categories, filteredResults, search }
})
