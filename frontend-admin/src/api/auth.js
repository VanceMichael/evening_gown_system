import request from './request'

// 管理员登录
export function adminLogin(data) {
  return request.post('/auth/admin/login', data)
}

// 获取当前用户信息
export function getUserInfo() {
  return request.get('/auth/info')
}

// 退出登录
export function logout() {
  return request.post('/auth/logout')
}
