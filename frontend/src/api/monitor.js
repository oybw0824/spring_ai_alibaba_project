import request from './request'

export const monitorApi = {
  getOverview: () => request.get('/monitor/overview'),
  getCallStats: (params) => request.get('/monitor/stats/calls', { params }),
  getResponseTime: (params) => request.get('/monitor/stats/response-time', { params }),
  getTokenUsage: (params) => request.get('/monitor/stats/tokens', { params }),
  getSystemResource: () => request.get('/monitor/resources'),
  searchLogs: (params) => request.get('/monitor/logs', { params })
}
