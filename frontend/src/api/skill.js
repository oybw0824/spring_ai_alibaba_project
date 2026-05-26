import request from './request'

export const skillApi = {
  list: (params) => request.get('/skills', { params }),
  getById: (id) => request.get(`/skills/${id}`),
  create: (data) => request.post('/skills', data),
  update: (id, data) => request.put(`/skills/${id}`, data),
  delete: (id) => request.delete(`/skills/${id}`),
  hotReload: (id) => request.post(`/skills/${id}/reload`),
  enable: (id) => request.put(`/skills/${id}/enable`),
  disable: (id) => request.put(`/skills/${id}/disable`),
  execute: (id, context) => request.post(`/skills/${id}/execute`, context),
  export: (id) => request.get(`/skills/${id}/export`)
}
