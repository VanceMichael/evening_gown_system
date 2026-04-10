import request from './request'

// 获取分类列表
export function getCategoryList(all = true) {
  return request.get('/category/list', { params: { all } })
}

// 获取分类详情
export function getCategoryDetail(id) {
  return request.get(`/category/${id}`)
}

// 创建分类
export function createCategory(data) {
  return request.post('/category', data)
}

// 更新分类
export function updateCategory(id, data) {
  return request.put(`/category/${id}`, data)
}

// 删除分类
export function deleteCategory(id) {
  return request.delete(`/category/${id}`)
}
