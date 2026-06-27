import request from '@/utils/request'

export function getRooms(params) {
  return request.get('/rooms', { params })
}

export function getRoom(id) {
  return request.get(`/rooms/${id}`)
}

export function createRoom(data) {
  return request.post('/rooms', data)
}

export function updateRoom(id, data) {
  return request.put(`/rooms/${id}`, data)
}

export function deleteRoom(id) {
  return request.delete(`/rooms/${id}`)
}

export function getVacantRooms(params) {
  return request.get('/rooms/vacant', { params })
}

export function recommendRoom(data) {
  return request.post('/rooms/recommend', data)
}

export function getRoomItems(roomId) {
  return request.get(`/rooms/${roomId}/items`)
}

export function assignRoomItem(roomId, data) {
  return request.post(`/rooms/${roomId}/items`, data)
}

export function updateRoomItem(roomId, itemId, data) {
  return request.put(`/rooms/${roomId}/items/${itemId}`, data)
}

export function removeRoomItem(roomId, itemId) {
  return request.delete(`/rooms/${roomId}/items/${itemId}`)
}
