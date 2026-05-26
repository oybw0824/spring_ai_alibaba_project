import request from './request'

export const chatApi = {
  createSession: (userId, agentId) => request.post('/chat/sessions', null, { params: { userId, agentId } }),
  getSession: (id) => request.get(`/chat/sessions/${id}`),
  getUserSessions: (userId) => request.get(`/chat/sessions/user/${userId}`),
  deleteSession: (id) => request.delete(`/chat/sessions/${id}`),
  getMessages: (dialogId) => request.get(`/chat/sessions/${dialogId}/messages`),
  clearHistory: (dialogId) => request.delete(`/chat/sessions/${dialogId}/history`)
}
