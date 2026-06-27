import request from '@/utils/request'

// 入居申請
export function getApplications(params) {
  return request.get('/move-in/applications', { params })
}

export function getApplication(id) {
  return request.get(`/move-in/applications/${id}`)
}

export function createApplication(data) {
  return request.post('/move-in/applications', data)
}

export function approveApplication(id, data) {
  return request.put(`/move-in/applications/${id}/approve`, data)
}

export function rejectApplication(id, data) {
  return request.put(`/move-in/applications/${id}/reject`, data)
}

export function updateApplication(id, data) {
  return request.put(`/move-in/applications/${id}`, data)
}

export function deleteApplication(id) {
  return request.delete(`/move-in/applications/${id}`)
}

// 入退履歴
export function assignRoom(data) {
  return request.post('/occupancy/assign', data)
}

export function getOccupancyHistory(params) {
  return request.get('/occupancy/history', { params })
}

export function getOccupancyDetail(id) {
  return request.get(`/occupancy/history/${id}`)
}

export function checkoutOccupancy(id, data) {
  return request.put(`/occupancy/${id}/checkout`, data)
}

// 入居者の現在の在住情報を取得（退居申請用）
export function getActiveOccupancy(residentId) {
  return request.get(`/occupancy/active/${residentId}`)
}

// 全入退履歴削除
export function deleteAllHistory() {
  return request.delete('/occupancy/history/all')
}
