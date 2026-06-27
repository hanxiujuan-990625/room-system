import request from '@/utils/request'

// 認証
export function login(data) {
  return request.post('/auth/login', data)
}

export function logout() {
  return request.post('/auth/logout')
}

export function getCurrentUser() {
  return request.get('/auth/me')
}

export function changePassword(data) {
  return request.put('/auth/password', data)
}

// ユーザー管理
export function getUsers(params) {
  return request.get('/users', { params })
}

export function createUser(data) {
  return request.post('/users', data)
}

export function updateUser(id, data) {
  return request.put(`/users/${id}`, data)
}

export function toggleUserActive(id) {
  return request.put(`/users/${id}/activate`)
}

// ロール管理
export function getRoles(params) {
  return request.get('/roles', { params })
}

export function createRole(data) {
  return request.post('/roles', data)
}

export function updateRole(id, data) {
  return request.put(`/roles/${id}`, data)
}

export function assignPermissions(roleId, data) {
  return request.put(`/roles/${roleId}/permissions`, data)
}

// 操作ログ
export function getAuditLogs(params) {
  return request.get('/audit-logs', { params })
}

export function exportAuditLogs(params) {
  return request.get('/audit-logs/export', { params, responseType: 'blob' })
}

// システム設定
export function getSettings() {
  return request.get('/settings')
}

export function updateSetting(key, data) {
  return request.put(`/settings/${key}`, data)
}
