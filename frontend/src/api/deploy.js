import request from './request'

export const deployApi = {
  list: (params) => request.get('/deploy', { params }),
  getById: (id) => request.get(`/deploy/${id}`),
  create: (data) => request.post('/deploy', data),
  update: (id, data) => request.put(`/deploy/${id}`, data),
  delete: (id) => request.delete(`/deploy/${id}`),
  publish: (id) => request.post(`/deploy/${id}/publish`),
  offline: (id) => request.post(`/deploy/${id}/offline`),
  grayPublish: (id, grayConfig) => request.post(`/deploy/${id}/gray`, grayConfig),
  rollback: (id) => request.post(`/deploy/${id}/rollback`),
  generateKey: (id) => request.post(`/deploy/${id}/generate-key`)
}
