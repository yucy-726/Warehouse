<template>
  <el-container style="height: 100vh;">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar" style="transition: width 0.3s;">
      <div class="logo-container" :class="{ 'logo-collapsed': isCollapse }">
        <div class="logo-icon">
          <el-icon :size="isCollapse ? 28 : 32" color="#409EFF"><Box /></el-icon>
        </div>
        <h2 v-if="!isCollapse" class="logo-text">合作社仓储系统</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        class="sidebar-menu"
        @select="handleMenuSelect"
        background-color="transparent"
        text-color="#b8c5d6"
        active-text-color="#409EFF"
      >
        <el-menu-item index="dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-menu-item v-if="authStore.isAdmin" index="users">
          <el-icon><User /></el-icon>
          <template #title>成员管理</template>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuditor" index="products">
          <el-icon><Goods /></el-icon>
          <template #title>农产品管理</template>
        </el-menu-item>
        <el-menu-item index="orders">
          <el-icon><Document /></el-icon>
          <template #title>出入库管理</template>
        </el-menu-item>
        <el-menu-item index="inventory">
          <el-icon><Box /></el-icon>
          <template #title>库存管理</template>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuditor" index="suppliers">
          <el-icon><OfficeBuilding /></el-icon>
          <template #title>客户管理</template>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuditor" index="purchases">
          <el-icon><ShoppingCart /></el-icon>
          <template #title>采购管理</template>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuditor" index="stockCheck">
          <el-icon><Notebook /></el-icon>
          <template #title>库存盘点</template>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuditor" index="transfers">
          <el-icon><Switch /></el-icon>
          <template #title>调拨管理</template>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuditor" index="returns">
          <el-icon><RefreshLeft /></el-icon>
          <template #title>退货管理</template>
        </el-menu-item>
        <el-menu-item v-if="authStore.isAdmin || authStore.canViewReports" index="settlements">
          <el-icon><Money /></el-icon>
          <template #title>结算管理</template>
        </el-menu-item>
        <el-menu-item v-if="!authStore.isAuditor" index="locations">
          <el-icon><OfficeBuilding /></el-icon>
          <template #title>库位管理</template>
        </el-menu-item>
        <el-menu-item v-if="authStore.isAdmin || authStore.isAuditor" index="logs">
          <el-icon><Tickets /></el-icon>
          <template #title>操作日志</template>
        </el-menu-item>
        <el-menu-item v-if="authStore.isAdmin || authStore.canViewReports" index="reports">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>报表分析</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="20">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute.meta?.title || currentPageTitle">
              {{ currentRoute.meta?.title || currentPageTitle }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 通知铃铛 -->
          <el-badge :value="pendingCount" :hidden="pendingCount === 0" :max="99" class="notification-badge">
            <el-icon class="notification-icon" :size="20" @click="$router.push('/orders')"><Bell /></el-icon>
          </el-badge>
          <el-divider direction="vertical" />
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <el-avatar :size="32" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                {{ authStore.userName ? authStore.userName.charAt(0) : 'U' }}
              </el-avatar>
              <span v-if="!isCollapse" class="username">{{ authStore.userName || '未登录' }}</span>
              <el-tag v-if="authStore.userRole && !isCollapse" size="small" :type="roleTagType">{{ roleLabel }}</el-tag>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided style="color: #f56c6c;">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Box, Odometer, User, Goods, Document, OfficeBuilding,
  DataAnalysis, ArrowDown, SwitchButton, Bell, Expand, Fold,
  ShoppingCart, Notebook, Switch, RefreshLeft, Money, Tickets
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import api from '@/api'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const activeMenu = ref('dashboard')
const isCollapse = ref(false)
const pendingCount = computed(() => authStore.pendingCount)
let timer = null

// 路由变化同步侧边栏高亮
router.afterEach((to) => {
  const segment = to.path.split('/')[1]
  if (segment) activeMenu.value = segment
})

const currentRoute = computed(() => route)

const pageTitleMap = {
  dashboard: '仪表盘',
  users: '成员管理',
  products: '农产品管理',
  orders: '出入库管理',
  inventory: '库存管理',
  suppliers: '客户管理',
  reports: '报表分析'
}

const currentPageTitle = computed(() => pageTitleMap[activeMenu.value] || '')

const roleLabel = computed(() => {
  const map = {
    ADMIN: '系统管理员',
    MANAGER: '仓库经理',
    OPERATOR: '仓储操作员',
    AUDITOR: '财务审计员'
  }
  return map[authStore.userRole] || authStore.userRole
})

const roleTagType = computed(() => {
  const map = { ADMIN: 'danger', MANAGER: 'warning', OPERATOR: '', AUDITOR: 'info' }
  return map[authStore.userRole] ?? 'info'
})

const handleMenuSelect = (key) => {
  activeMenu.value = key
  router.push(`/${key}`)
}

const handleCommand = async (command) => {
  switch (command) {
    case 'logout':
      await authStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
      break
    case 'profile':
      ElMessage.info('个人中心开发中')
      break
  }
}

// 轮询待审核单据数量
const loadPendingCount = () => authStore.refreshPendingCount()

onMounted(() => {
  loadPendingCount()
  timer = setInterval(loadPendingCount, 30000) // 每 30 秒刷新
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.sidebar {
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  overflow-x: hidden;
  overflow-y: auto;
}

.logo-container {
  display: flex;
  align-items: center;
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  gap: 12px;
}

.logo-collapsed {
  justify-content: center;
  padding: 20px 8px;
}

.logo-icon {
  width: 48px;
  height: 48px;
  min-width: 48px;
  background: rgba(64, 158, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-text {
  color: #fff;
  font-size: 17px;
  font-weight: 600;
  margin: 0;
  white-space: nowrap;
}

.sidebar-menu {
  border-right: none;
  padding-top: 12px;
}

.sidebar-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  margin: 4px 10px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(64, 158, 255, 0.1) !important;
}

.sidebar-menu .el-menu-item.is-active {
  background: rgba(64, 158, 255, 0.2) !important;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 240px;
}

.header {
  height: 56px !important;
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
  color: #606266;
  transition: color 0.3s;
}

.collapse-btn:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.notification-badge {
  cursor: pointer;
}

.notification-icon {
  color: #606266;
  transition: color 0.3s;
}

.notification-icon:hover {
  color: #409eff;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  gap: 8px;
}

.user-dropdown:hover {
  background: #f5f7fa;
}

.username {
  color: #303133;
  font-weight: 500;
  font-size: 14px;
}

.main-content {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
