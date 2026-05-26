import request from './request'

export const agentApi = {
  list: (params) => request.get('/agents', { params }),
  getById: (id) => request.get(`/agents/${id}`),
  create: (data) => request.post('/agents', data),
  update: (id, data) => request.put(`/agents/${id}`, data),
  delete: (id) => request.delete(`/agents/${id}`),
  changeStatus: (id, status) => request.put(`/agents/${id}/status`, null, { params: { status } }),
  clone: (id, newName) => request.post(`/agents/${id}/clone`, null, { params: { newName } }),
  publish: (id, grayConfig) => request.post(`/agents/${id}/publish`, grayConfig),
  offline: (id) => request.post(`/agents/${id}/offline`)
}
