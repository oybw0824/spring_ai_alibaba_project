import request from './request'

export const toolApi = {
  list: (params) => request.get('/tools', { params }),
  getById: (id) => request.get(`/tools/${id}`),
  create: (data) => request.post('/tools', data),
  update: (id, data) => request.put(`/tools/${id}`, data),
  delete: (id) => request.delete(`/tools/${id}`),
  invoke: (id, params) => request.post(`/tools/${id}/invoke`, params),
  enable: (id) => request.put(`/tools/${id}/enable`),
  disable: (id) => request.put(`/tools/${id}/disable`),
  getBuiltin: () => request.get('/tools/builtin')
}
