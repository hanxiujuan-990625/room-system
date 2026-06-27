import request from '@/utils/request'

export function uploadImportFile(data) {
  return request.post('/imports/upload', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getImportPreview(jobId) {
  return request.get(`/imports/${jobId}/preview`)
}

export function executeImport(jobId) {
  return request.post(`/imports/${jobId}/execute`)
}

export function getImportResult(jobId) {
  return request.get(`/imports/${jobId}`)
}

export function getImportJobs(params) {
  return request.get('/imports', { params })
}

export function getMappings(importType) {
  return request.get(`/imports/mappings/${importType}`)
}

export function saveMappings(importType, data) {
  return request.put(`/imports/mappings/${importType}`, data)
}
