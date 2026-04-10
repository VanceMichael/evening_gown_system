import request from './request'

// 获取订单列表
export function getOrderList(params) {
  return request.get('/order/list', { params })
}

// 获取订单详情
export function getOrderDetail(id) {
  return request.get(`/order/${id}`)
}

// 更新订单状态
export function updateOrderStatus(id, status) {
  return request.put(`/order/${id}/status`, { status })
}

// 取消订单
export function cancelOrder(id) {
  return request.delete(`/order/${id}`)
}

// 获取订单统计
export function getOrderStats() {
  return request.get('/order/stats')
}
