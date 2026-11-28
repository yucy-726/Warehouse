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

// ========== 请求拦截器：注入 Token ==========
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('accessToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// ========== 响应拦截器：统一处理 Result<T> + 401 自动刷新 Token ==========
let isRefreshing = false
let refreshQueue = []

api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    } else {
      if (!response.config?.silent) {
        ElMessage.error(res.message || '请求失败')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  async error => {
    const original = error.config

    // 401 未认证 → 尝试刷新 Token 并重试
    if (error.response?.status === 401 && !original._retry) {
      original._retry = true

      if (!isRefreshing) {
        isRefreshing = true
        try {
          const refreshToken = localStorage.getItem('refreshToken')
          if (!refreshToken) throw new Error('无 refreshToken')

          // 用原生 axios 调用刷新接口（不走拦截器，避免递归）
          const { data } = await axios.post('/api/auth/refresh', { refreshToken })
          if (data.code === 200) {
            const { accessToken, refreshToken: newRf } = data.data
            localStorage.setItem('accessToken', accessToken)
            localStorage.setItem('refreshToken', newRf)

            // 重放队列中的请求
            refreshQueue.forEach(cb => cb(accessToken))
            refreshQueue = []

            original.headers.Authorization = `Bearer ${accessToken}`
            return api(original)
          }
          throw new Error(data.message || '刷新Token失败')
        } catch {
          refreshQueue = []
          localStorage.clear()
          window.location.href = '/login'
          return Promise.reject(error)
        } finally {
          isRefreshing = false
        }
      }

      // 正在刷新中 → 将请求加入队列
      return new Promise(resolve => {
        refreshQueue.push(token => {
          original.headers.Authorization = `Bearer ${token}`
          resolve(api(original))
        })
      })
    }

    // 403 权限不足
    if (error.response?.status === 403) {
      ElMessage.error('权限不足，无法执行该操作')
      return Promise.reject(error)
    }

    // 其他错误（silent: true 时不弹提示）
    if (!error.config?.silent) {
      const msg = error.response?.data?.message || error.message || '网络请求失败'
      ElMessage.error(msg)
    }
    return Promise.reject(error)
  }
)

// API 接口
export default {
  // 认证
  auth: {
    login: (data) => api.post('/auth/login', data),
    refresh: (data) => api.post('/auth/refresh', data),
    me: () => api.get('/auth/me'),
    logout: () => api.post('/auth/logout')
  },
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
    delete: (id) => api.delete(`/inventory/delete/${id}`),
    lowStock: (config = {}) => api.get('/inventory/lowStock', config),
    expiringSoon: (days = 7, config = {}) => api.get(`/inventory/expiringSoon?days=${days}`, config),
    expired: (config = {}) => api.get('/inventory/expired', config)
  },
  // 供应商
  supplier: {
    findById: (id) => api.get(`/supplier/findById/${id}`),
    findAll: () => api.get('/supplier/findAll'),
    insert: (data) => api.post('/supplier/insert', data),
    update: (data) => api.put('/supplier/update', data),
    delete: (id) => api.delete(`/supplier/delete/${id}`)
  },
  // 产品分类
  category: {
    findById: (id) => api.get(`/category/findById/${id}`),
    findAll: () => api.get('/category/findAll'),
    insert: (data) => api.post('/category/insert', data),
    update: (data) => api.put('/category/update', data),
    delete: (id) => api.delete(`/category/delete/${id}`)
  },
  // 库位管理
  location: {
    findById: (id) => api.get(`/location/findById/${id}`),
    findAll: () => api.get('/location/findAll'),
    insert: (data) => api.post('/location/insert', data),
    update: (data) => api.put('/location/update', data),
    delete: (id) => api.delete(`/location/delete/${id}`)
  },
  // 采购单
  purchase: {
    findById: (id) => api.get(`/purchase/findById/${id}`),
    findAll: () => api.get('/purchase/findAll'),
    insert: (data) => api.post('/purchase/insert', data),
    update: (data) => api.put('/purchase/update', data),
    delete: (id) => api.delete(`/purchase/delete/${id}`),
    approve: (id) => api.put(`/purchase/approve/${id}`),
    complete: (id) => api.put(`/purchase/complete/${id}`),
    cancel: (id) => api.put(`/purchase/cancel/${id}`)
  },
  // 库存盘点
  stockCheck: {
    findById: (id) => api.get(`/stockCheck/findById/${id}`),
    findAll: () => api.get('/stockCheck/findAll'),
    insert: (data) => api.post('/stockCheck/insert', data),
    submit: (id) => api.put(`/stockCheck/submit/${id}`),
    confirm: (id) => api.put(`/stockCheck/confirm/${id}`),
    delete: (id) => api.delete(`/stockCheck/delete/${id}`)
  },
  // 库存调拨
  stockTransfer: {
    findById: (id) => api.get(`/stockTransfer/findById/${id}`),
    findAll: () => api.get('/stockTransfer/findAll'),
    insert: (data) => api.post('/stockTransfer/insert', data),
    approve: (id) => api.put(`/stockTransfer/approve/${id}`),
    cancel: (id) => api.put(`/stockTransfer/cancel/${id}`),
    delete: (id) => api.delete(`/stockTransfer/delete/${id}`)
  },
  // 退货单
  returnOrder: {
    findById: (id) => api.get(`/returnOrder/findById/${id}`),
    findAll: () => api.get('/returnOrder/findAll'),
    insert: (data) => api.post('/returnOrder/insert', data),
    approve: (id) => api.put(`/returnOrder/approve/${id}`),
    cancel: (id) => api.put(`/returnOrder/cancel/${id}`),
    delete: (id) => api.delete(`/returnOrder/delete/${id}`)
  },
  // 结算记录
  settlement: {
    findById: (id) => api.get(`/settlement/findById/${id}`),
    findAll: () => api.get('/settlement/findAll'),
    insert: (data) => api.post('/settlement/insert', data),
    update: (data) => api.put('/settlement/update', data),
    delete: (id) => api.delete(`/settlement/delete/${id}`)
  },
  // 操作日志
  log: {
    findAll: () => api.get('/log/findAll')
  },
  // 系统通知
  notification: {
    findAll: () => api.get('/notification/findAll'),
    unreadCount: () => api.get('/notification/unreadCount'),
    markRead: (id) => api.put(`/notification/markRead/${id}`),
    markAllRead: () => api.put('/notification/markAllRead')
  }
}
