import request from './request'

// 获取仪表盘数据
export function getDashboard() {
  return request.get('/statistics/dashboard')
}

// 获取销售统计
export function getSalesStatistics(params) {
  return request.get('/statistics/sales', { params })
}

// 获取订单统计
export function getOrderStatistics() {
  return request.get('/statistics/orders')
}

// 获取用户统计
export function getUserStatistics() {
  return request.get('/statistics/users')
}
