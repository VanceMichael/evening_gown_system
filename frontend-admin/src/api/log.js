import request from './request'

// 获取日志列表
export function getLogList(params) {
  return request.get('/log/list', { params })
}

// 清空日志
export function clearLogs() {
  return request.delete('/log/clear')
}
