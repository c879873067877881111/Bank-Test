import { ref } from 'vue'
import { getLikes, addLike, updateLike, deleteLike } from '../api/likeList.js'

export function useLikeList() {
  const likes = ref([])
  const loading = ref(false)
  const error = ref(null)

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

  async function createLike(form) {
    await addLike(form)
    await fetchLikes()
  }

  async function editLike(sn, form) {
    await updateLike(sn, form)
    await fetchLikes()
  }

  async function removeLike(sn) {
    await deleteLike(sn)
    await fetchLikes()
  }

  return { likes, loading, error, fetchLikes, createLike, editLike, removeLike }
}
