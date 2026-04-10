import request from './request'

// 获取预约列表
export function getAppointmentList(params) {
  return request.get('/appointment/list', { params })
}

// 获取预约详情
export function getAppointmentDetail(id) {
  return request.get(`/appointment/${id}`)
}

// 更新预约状态
export function updateAppointmentStatus(id, status) {
  return request.put(`/appointment/${id}/status`, { status })
}

// 取消预约
export function cancelAppointment(id) {
  return request.delete(`/appointment/${id}`)
}
