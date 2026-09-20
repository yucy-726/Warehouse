import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 axios 实例
const api = axios.create({
  baseURL: '/api', // 与 vite.config.js 中的代理配置对应
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 可以在这里添加 token 等认证信息
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器：统一处理后端 Result<T> 结构
// 后端返回: { code: 200, message: 'success', data: ... }
api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    console.error('API 请求错误:', error)
    ElMessage.error(error.message || '网络异常')
    return Promise.reject(error)
  }
)

// API 接口
export default {
  // 合作社成员
  member: {
    findById: (id) => api.get(`/member/findById/${id}`),
    findAll: () => api.get('/member/findAll'),
    insert: (member) => api.post('/member/insert', member),
    update: (member) => api.put('/member/update', member),
    delete: (id) => api.delete(`/member/delete/${id}`)
  },
  // 农产品
  product: {
    findById: (id) => api.get(`/product/findById/${id}`),
    findAll: () => api.get('/product/findAll'),
    insert: (product) => api.post('/product/insert', product),
    update: (product) => api.put('/product/update', product),
    delete: (id) => api.delete(`/product/delete/${id}`)
  },
  // 客户
  customer: {
    findById: (id) => api.get(`/customer/findById/${id}`),
    findAll: () => api.get('/customer/findAll'),
    insert: (customer) => api.post('/customer/insert', customer),
    update: (customer) => api.put('/customer/update', customer),
    delete: (id) => api.delete(`/customer/delete/${id}`)
  },
  // 出入库单据
  order: {
    findById: (id) => api.get(`/order/findById/${id}`),
    findAll: () => api.get('/order/findAll'),
    insert: (order) => api.post('/order/insert', order),
    update: (order) => api.put('/order/update', order),
    delete: (id) => api.delete(`/order/delete/${id}`),
    approve: (id) => api.put(`/order/approve/${id}`),
    complete: (id) => api.put(`/order/complete/${id}`),
    cancel: (id) => api.put(`/order/cancel/${id}`)
  },
  // 库存
  inventory: {
    findById: (id) => api.get(`/inventory/findById/${id}`),
    findAll: () => api.get('/inventory/findAll'),
    insert: (inv) => api.post('/inventory/insert', inv),
    update: (inv) => api.put('/inventory/update', inv),
    delete: (id) => api.delete(`/inventory/delete/${id}`)
  }
}
