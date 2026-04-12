import axios from 'axios'

// API 基底設定，透過 Vite proxy 轉發至後端
const api = axios.create({
  baseURL: '/api'
})

// 查詢喜好金融商品清單
export function getLikes() {
  return api.get('/likes')
}

// 新增喜好金融商品
export function addLike(data) {
  return api.post('/likes', data)
}

// 更改喜好金融商品資訊
export function updateLike(sn, data) {
  return api.put(`/likes/${sn}`, data)
}

// 刪除喜好金融商品
export function deleteLike(sn) {
  return api.delete(`/likes/${sn}`)
}

// 取得目前登入使用者資訊
export function getCurrentUser() {
  return api.get('/users/me')
}
