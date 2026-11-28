import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref(localStorage.getItem('accessToken') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const user = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const pendingCount = ref(0)

  // 刷新待审核单据数（供 MainLayout 和 Orders 共用）
  async function refreshPendingCount() {
    try {
      const data = await api.order.findAll()
      const orders = Array.isArray(data) ? data : []
      pendingCount.value = orders.filter(o => o.status === 'PENDING').length
    } catch {
      // 静默失败
    }
  }

  // 解析 JWT 过期时间
  const isTokenExpired = (t) => {
    if (!t) return true
    try {
      const payload = JSON.parse(atob(t.split('.')[1]))
      return payload.exp * 1000 < Date.now()
    } catch {
      return true
    }
  }

  // 计算属性
  const isLoggedIn = computed(() => !!token.value && !!user.value && !isTokenExpired(token.value))
  const userRole = computed(() => user.value?.role || '')
  const userName = computed(() => user.value?.name || '')
  // 角色判断
  const isAdmin = computed(() => userRole.value === 'ADMIN')         // 系统管理员
  const isManager = computed(() => userRole.value === 'MANAGER')     // 仓库经理
  const isOperator = computed(() => userRole.value === 'OPERATOR')   // 仓储操作员
  const isAuditor = computed(() => userRole.value === 'AUDITOR')     // 财务审计员
  // 便捷组合
  const canManageOrder = computed(() => ['ADMIN', 'MANAGER', 'OPERATOR'].includes(userRole.value))   // 创建/修改单据
  const canApproveOrder = computed(() => ['ADMIN', 'MANAGER'].includes(userRole.value))               // 审核/完成/取消
  const canManageInventory = computed(() => ['ADMIN', 'MANAGER', 'OPERATOR'].includes(userRole.value)) // 库存调整
  const canViewReports = computed(() => ['ADMIN', 'MANAGER', 'AUDITOR'].includes(userRole.value))      // 报表查看

  // 登录
  async function login(username, password) {
    const data = await api.auth.login({ username, password })
    // 响应拦截器已解包 res.data，data 即 LoginResponse
    setTokens(data.accessToken, data.refreshToken)
    setUser(data.user)
    return true
  }

  // 登出
  async function logout() {
    try {
      await api.auth.logout()
    } catch {
      // 忽略登出接口错误
    }
    clearAuth()
  }

  // 刷新 Token
  async function refreshTokens() {
    const data = await api.auth.refresh({
      refreshToken: refreshToken.value
    })
    // 响应拦截器已解包 res.data，data 即 LoginResponse
    setTokens(data.accessToken, data.refreshToken)
    setUser(data.user)
    return true
  }

  // 设置 Token
  function setTokens(access, refresh) {
    token.value = access
    refreshToken.value = refresh
    localStorage.setItem('accessToken', access)
    localStorage.setItem('refreshToken', refresh)
  }

  // 设置用户信息
  function setUser(u) {
    user.value = u
    localStorage.setItem('userInfo', JSON.stringify(u))
  }

  // 清除认证状态
  function clearAuth() {
    token.value = ''
    refreshToken.value = ''
    user.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('userInfo')
  }

  return {
    token, refreshToken, user, pendingCount,
    isLoggedIn, userRole, userName,
    isAdmin, isManager, isOperator, isAuditor,
    canManageOrder, canApproveOrder, canManageInventory, canViewReports,
    login, logout, refreshTokens, setTokens, setUser, clearAuth, refreshPendingCount
  }
})
