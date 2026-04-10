import request from './request'

// 获取用户列表
export function getUserList(params) {
  return request.get('/user/list', { params })
}

// 获取用户详情
export function getUserDetail(id) {
  return request.get(`/user/${id}`)
}

// 更新用户
export function updateUser(id, data) {
  return request.put(`/user/${id}`, data)
}

// 删除用户
export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

// 更新用户状态
export function updateUserStatus(id, status) {
  return request.put(`/user/${id}/status`, { status })
}
