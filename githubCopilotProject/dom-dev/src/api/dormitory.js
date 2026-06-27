import request from '@/utils/request'

export function getDormitories(params) {
  return request.get('/dormitories', { params })
}

export function getDormitory(id) {
  return request.get(`/dormitories/${id}`)
}

export function createDormitory(data) {
  return request.post('/dormitories', data)
}

export function updateDormitory(id, data) {
  return request.put(`/dormitories/${id}`, data)
}

export function deleteDormitory(id) {
  return request.delete(`/dormitories/${id}`)
}
