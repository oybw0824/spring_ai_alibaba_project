import request from './request'

export const modelApi = {
  list: (params) => request.get('/models', { params }),
  getById: (id) => request.get(`/models/${id}`),
  create: (data) => request.post('/models', data),
  update: (id, data) => request.put(`/models/${id}`, data),
  delete: (id) => request.delete(`/models/${id}`),
  start: (id) => request.post(`/models/${id}/start`),
  stop: (id) => request.post(`/models/${id}/stop`),
  restart: (id) => request.post(`/models/${id}/restart`),
  getResources: (id) => request.get(`/models/${id}/resources`),
  getPrimary: () => request.get('/models/primary'),
  switchPrimary: (id) => request.post(`/models/${id}/switch-primary`)
}
