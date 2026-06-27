import request from '@/utils/request'

// 費用規則
export function getFeeRules(params) {
  return request.get('/fee-rules', { params })
}

export function createFeeRule(data) {
  return request.post('/fee-rules', data)
}

export function updateFeeRule(id, data) {
  return request.put(`/fee-rules/${id}`, data)
}

// 請求書
export function getBills(params) {
  return request.get('/bills', { params })
}

export function getBill(id) {
  return request.get(`/bills/${id}`)
}

export function calculateBills(data) {
  return request.post('/bills/calculate', data)
}

export function confirmBill(id, data) {
  return request.put(`/bills/${id}/confirm`, data)
}

export function exportBills(params) {
  return request.get('/bills/export', { params, responseType: 'blob' })
}

// 支払い記録
export function getPayments(params) {
  return request.get('/payments', { params })
}

export function createPayment(data) {
  return request.post('/payments', data)
}
