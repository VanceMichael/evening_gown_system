import request from './request'

// 获取礼服列表
export function getDressList(params) {
  return request.get('/dress/list', { params })
}

// 获取礼服详情
export function getDressDetail(id) {
  return request.get(`/dress/${id}`)
}

// 创建礼服
export function createDress(data) {
  return request.post('/dress', data)
}

// 更新礼服
export function updateDress(id, data) {
  return request.put(`/dress/${id}`, data)
}

// 删除礼服
export function deleteDress(id) {
  return request.delete(`/dress/${id}`)
}

// 更新礼服状态
export function updateDressStatus(id, status) {
  return request.put(`/dress/${id}/status`, { status })
}
