import request from '@/utils/request'

export function getItems(params) {
  return request.get('/items', { params })
}

export function getItem(id) {
  return request.get(`/items/${id}`)
}

export function createItem(data) {
  return request.post('/items', data)
}

export function updateItem(id, data) {
  return request.put(`/items/${id}`, data)
}

export function deleteItem(id) {
  return request.delete(`/items/${id}`)
}

export function stockIn(id, data) {
  return request.post(`/items/${id}/stock-in`, data)
}

export function stockOut(id, data) {
  return request.post(`/items/${id}/stock-out`, data)
}

export function getLowStockItems(params) {
  return request.get('/items/low-stock', { params })
}
