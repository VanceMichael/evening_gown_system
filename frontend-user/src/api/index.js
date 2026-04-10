import request from './request'

// 认证
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getUserInfo = () => request.get('/auth/info')
export const logout = () => request.post('/auth/logout')

// 分类
export const getCategoryList = () => request.get('/category/list')

// 礼服
export const getDressList = (params) => request.get('/dress/list', { params })
export const getDressDetail = (id) => request.get(`/dress/${id}`)
export const getHotDress = (limit = 10) => request.get('/dress/hot', { params: { limit } })
export const getNewDress = (limit = 10) => request.get('/dress/new', { params: { limit } })
export const getRecommendDress = (limit = 10) => request.get('/dress/recommend', { params: { limit } })

// 购物车
export const getCart = () => request.get('/cart')
export const addToCart = (data) => request.post('/cart/add', data)
export const updateCartItem = (id, quantity) => request.put(`/cart/item/${id}`, { quantity })
export const removeCartItem = (id) => request.delete(`/cart/item/${id}`)
export const clearCart = () => request.delete('/cart/clear')

// 订单
export const createOrder = (data) => request.post('/order', data)
export const getMyOrders = (params) => request.get('/order/my', { params })
export const getOrderDetail = (id) => request.get(`/order/${id}`)
export const cancelOrder = (id) => request.delete(`/order/${id}`)
export const confirmReceive = (id) => request.put(`/order/${id}/status`, { status: 4 })

// 支付
export const createPayment = (orderNo, paymentMethod) => request.post('/payment/create', { orderNo, paymentMethod })
export const mockPayment = (paymentNo) => request.post('/payment/callback', { paymentNo, success: true })
export const getPaymentStatus = (orderNo) => request.get(`/payment/${orderNo}/status`)

// 预约
export const createAppointment = (data) => request.post('/appointment', data)
export const getMyAppointments = (params) => request.get('/appointment/my', { params })
export const cancelAppointment = (id) => request.delete(`/appointment/${id}`)

// 收藏
export const getFavorites = (params) => request.get('/favorite/list', { params })
export const addFavorite = (dressId) => request.post(`/favorite/${dressId}`)
export const removeFavorite = (dressId) => request.delete(`/favorite/${dressId}`)
export const checkFavorite = (dressId) => request.get(`/favorite/check/${dressId}`)

// 评价
export const getDressReviews = (dressId, params) => request.get(`/review/dress/${dressId}`, { params })
export const createReview = (data) => request.post('/review', data)

// 用户
export const updateProfile = (data) => request.put('/user/profile', data)
export const updatePassword = (data) => request.put('/user/password', data)

// 文件
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
