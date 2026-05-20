import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

api.interceptors.response.use(
  response => response.data,
  error => {
    const message = error.response?.data?.message || '请求失败'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

// 商品相关API
export const productApi = {
  getList: (params) => api.get('/api/products', { params }),
  getDetail: (id) => api.get(`/api/products/${id}`),
  search: (keyword) => api.get('/api/products/search', { params: { keyword } }),
  getByCategory: (category) => api.get(`/api/products/category/${category}`)
}

// 购物车API
export const cartApi = {
  getList: () => api.get('/api/cart'),
  addItem: (data) => api.post('/api/cart', data),
  updateItem: (id, quantity) => api.put(`/api/cart/${id}`, { quantity }),
  removeItem: (id) => api.delete(`/api/cart/${id}`),
  clearCart: () => api.delete('/api/cart/clear')
}

// 订单API
export const orderApi = {
  create: (data) => api.post('/api/orders', data),
  getList: (params) => api.get('/api/orders', { params }),
  getDetail: (id) => api.get(`/api/orders/${id}`),
  cancel: (id) => api.put(`/api/orders/${id}/cancel`),
  pay: (id, paymentData) => api.post(`/api/orders/${id}/pay`, paymentData),
  confirmReceive: (id) => api.put(`/api/orders/${id}/receive`),
  review: (id, reviewData) => api.post(`/api/orders/${id}/review`, reviewData)
}

// 秒杀活动API
export const seckillApi = {
  getActivityList: () => api.get('/api/seckill-activities'),
  getActivityDetail: (id) => api.get(`/api/seckill-activities/${id}`),
  seckillBuy: (activityId, productId) => api.post('/api/seckill/buy', { activityId, productId })
}

// 用户API
export const userApi = {
  login: (data) => api.post('/api/users/login', data),
  register: (data) => api.post('/api/users/register', data),
  getInfo: () => api.get('/api/users/info'),
  updateInfo: (data) => api.put('/api/users/info', data),
  getAddressList: () => api.get('/api/addresses'),
  addAddress: (data) => api.post('/api/addresses', data),
  updateAddress: (id, data) => api.put(`/api/addresses/${id}`, data),
  deleteAddress: (id) => api.delete(`/api/addresses/${id}`),
  getFavorites: () => api.get('/api/favorites'),
  addFavorite: (productId) => api.post('/api/favorites', { productId }),
  removeFavorite: (productId) => api.delete(`/api/favorites/${productId}`)
}

// 售后API
export const afterSaleApi = {
  createReturn: (data) => api.post('/api/after-sales', data),
  getList: (params) => api.get('/api/after-sales', { params }),
  getDetail: (id) => api.get(`/api/after-sales/${id}`),
  cancelReturn: (id) => api.put(`/api/after-sales/${id}/cancel`),
  fillLogistics: (id, logisticsData) => api.put(`/api/after-sales/${id}/logistics`, logisticsData)
}

// 钱包/票务API
export const walletApi = {
  getBalance: () => api.get('/api/wallet/balance'),
  recharge: (amount) => api.post('/api/wallet/recharge', { amount }),
  saveTicket: (orderNo) => api.post('/api/wallet/ticket', { orderNo }),
  getTickets: () => api.get('/api/wallet/tickets')
}

// 优惠券API
export const couponApi = {
  getList: () => api.get('/api/coupons'),
  receive: (couponId) => api.post(`/api/coupons/${couponId}/receive`),
  getCoupons: (status) => api.get('/api/user/coupons', { params: { status } })
}

export default api
