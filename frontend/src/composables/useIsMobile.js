import { ref, onMounted, onUnmounted } from 'vue'

// 螢幕寬度 768px 以下當作「手機」:表格太寬,手機改用卡片顯示
const MOBILE_QUERY = '(max-width: 768px)'

// 回傳一個 ref:true = 手機寬度。轉向或調整視窗大小時會自動更新
export function useIsMobile() {
  const isMobile = ref(window.matchMedia(MOBILE_QUERY).matches)
  let mediaQuery = null
  const update = (event) => {
    isMobile.value = event.matches
  }

  onMounted(() => {
    mediaQuery = window.matchMedia(MOBILE_QUERY)
    mediaQuery.addEventListener('change', update)
  })
  onUnmounted(() => {
    mediaQuery?.removeEventListener('change', update)
  })

  return isMobile
}
