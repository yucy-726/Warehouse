import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'users', name: 'Users', component: () => import('../views/Users.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'products', name: 'Products', component: () => import('../views/Products.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR'] } },
      { path: 'orders', name: 'Orders', component: () => import('../views/Orders.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR','AUDITOR'] } },
      { path: 'inventory', name: 'Inventory', component: () => import('../views/Inventory.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR','AUDITOR'] } },
      { path: 'suppliers', name: 'Suppliers', component: () => import('../views/Suppliers.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR'] } },
      { path: 'reports', name: 'Reports', component: () => import('../views/Reports.vue'), meta: { roles: ['ADMIN','MANAGER','AUDITOR'] } },
      { path: 'purchases', name: 'Purchases', component: () => import('../views/Purchases.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR','AUDITOR'] } },
      { path: 'locations', name: 'Locations', component: () => import('../views/Locations.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR','AUDITOR'] } },
      { path: 'stockCheck', name: 'StockCheck', component: () => import('../views/StockCheck.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR','AUDITOR'] } },
      { path: 'transfers', name: 'Transfers', component: () => import('../views/Transfers.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR','AUDITOR'] } },
      { path: 'returns', name: 'Returns', component: () => import('../views/Returns.vue'), meta: { roles: ['ADMIN','MANAGER','OPERATOR','AUDITOR'] } },
      { path: 'settlements', name: 'Settlements', component: () => import('../views/Settlements.vue'), meta: { roles: ['ADMIN','MANAGER','AUDITOR'] } },
      { path: 'logs', name: 'Logs', component: () => import('../views/Logs.vue'), meta: { roles: ['ADMIN','AUDITOR'] } },
      { path: 'notifications', name: 'Notifications', component: () => import('../views/Notifications.vue') },
      { path: ':pathMatch(.*)*', name: 'NotFound', component: () => import('../views/NotFound.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转登录页，角色权限校验
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  // 不需要认证的页面（登录页）→ 放行
  if (to.meta.requiresAuth === false) {
    if (authStore.isLoggedIn && to.path === '/login') {
      return next('/dashboard')
    }
    return next()
  }

  // 未登录或 token 过期 → 强制跳转登录页
  if (!authStore.isLoggedIn) {
    authStore.clearAuth()
    return next('/login')
  }

  // 角色权限校验
  if (to.meta.roles && !to.meta.roles.includes(authStore.userRole)) {
    return next('/dashboard')
  }

  next()
})

export default router