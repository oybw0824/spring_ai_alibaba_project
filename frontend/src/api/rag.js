import request from './request'

export const ragApi = {
  list: (params) => request.get('/rag', { params }),
  getById: (id) => request.get(`/rag/${id}`),
  create: (data) => request.post('/rag', data),
  update: (id, data) => request.put(`/rag/${id}`, data),
  delete: (id) => request.delete(`/rag/${id}`),
  uploadDocument: (id, file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post(`/rag/${id}/upload`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  processDocuments: (id) => request.post(`/rag/${id}/process`),
  search: (id, query, topK) => request.get(`/rag/${id}/search`, { params: { query, topK } }),
  rebuildIndex: (id) => request.post(`/rag/${id}/rebuild`)
}
