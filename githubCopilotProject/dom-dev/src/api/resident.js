import request from '@/utils/request'

export function getResidents(params) {
  return request.get('/residents', { params })
}

export function getResident(id) {
  return request.get(`/residents/${id}`)
}

export function syncResident(data) {
  return request.post('/residents/sync', data)
}

export function deleteResident(id) {
  return request.delete(`/residents/${id}`)
}
