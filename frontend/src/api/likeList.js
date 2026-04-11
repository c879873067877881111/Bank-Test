import axios from 'axios'

const api = axios.create({
  baseURL: '/api'
})

export function getLikes() {
  return api.get('/likes')
}

export function addLike(data) {
  return api.post('/likes', data)
}

export function updateLike(sn, data) {
  return api.put(`/likes/${sn}`, data)
}

export function deleteLike(sn) {
  return api.delete(`/likes/${sn}`)
}

export function getCurrentUser() {
  return api.get('/user/current')
}
