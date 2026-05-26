import request from './request'

export const authApi = {
  login: (username, password) => request.post('/auth/login', null, { params: { username, password } }),
  logout: () => request.post('/auth/logout'),
  getCurrentUser: () => request.get('/auth/current-user'),
  listUsers: (params) => request.get('/auth/users', { params }),
  getUser: (id) => request.get(`/auth/users/${id}`),
  createUser: (data) => request.post('/auth/users', data),
  updateUser: (id, data) => request.put(`/auth/users/${id}`, data),
  deleteUser: (id) => request.delete(`/auth/users/${id}`)
}
