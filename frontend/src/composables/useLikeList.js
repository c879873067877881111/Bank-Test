import { ref } from 'vue'
import { getLikes, addLike, updateLike, deleteLike } from '../api/likeList.js'

// 共用狀態：所有元件共享同一份喜好清單資料
const likes = ref([])
const loading = ref(false)
const error = ref(null)

export function useLikeList() {

  // 從後端取得喜好清單，更新共用狀態
  async function fetchLikes() {
    loading.value = true
    error.value = null
    try {
      const res = await getLikes()
      likes.value = res.data
    } catch (err) {
      error.value = err.response?.data?.message || err.message
    } finally {
      loading.value = false
    }
  }

  // 新增喜好商品後自動重新載入清單
  async function createLike(form) {
    await addLike(form)
    await fetchLikes()
  }

  // 更新喜好商品後自動重新載入清單
  async function editLike(sn, form) {
    await updateLike(sn, form)
    await fetchLikes()
  }

  // 刪除喜好商品後自動重新載入清單
  async function removeLike(sn) {
    await deleteLike(sn)
    await fetchLikes()
  }

  return { likes, loading, error, fetchLikes, createLike, editLike, removeLike }
}
