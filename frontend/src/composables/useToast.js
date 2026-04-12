import { ref } from 'vue'

// 全域通知訊息佇列
const toasts = ref([])
let nextId = 1

export function useToast() {
  // 顯示通知訊息，預設 3 秒後自動移除
  function show(message, type = 'success', duration = 3000) {
    const id = nextId++
    toasts.value.push({ id, message, type })
    setTimeout(() => {
      toasts.value = toasts.value.filter(t => t.id !== id)
    }, duration)
  }

  function success(message) { show(message, 'success') }
  function fail(message) { show(message, 'error', 4000) }

  return { toasts, success, fail }
}
