import request from './request'

// 获取评价列表
export function getReviewList(params) {
  return request.get('/review/list', { params })
}

// 审核评价
export function auditReview(id, status, reply) {
  return request.put(`/review/${id}/status`, { status, reply })
}

// 删除评价
export function deleteReview(id) {
  return request.delete(`/review/${id}`)
}
