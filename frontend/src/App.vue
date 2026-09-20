<template>
  <div id="app">
    <el-container style="height: 100vh;">
      <!-- 侧边栏 -->
      <el-aside width="240px" style="background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);">
        <div class="logo-container">
          <div class="logo-icon">
            <el-icon :size="32" color="#409EFF"><Box /></el-icon>
          </div>
          <h2 class="logo-text">合作社仓储系统</h2>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          @select="handleMenuSelect"
          background-color="transparent"
          text-color="#b8c5d6"
          active-text-color="#409EFF"
        >
          <el-menu-item index="dashboard">
            <el-icon><Odometer /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>成员管理</span>
          </el-menu-item>
          <el-menu-item index="products">
            <el-icon><Goods /></el-icon>
            <span>农产品管理</span>
          </el-menu-item>
          <el-menu-item index="orders">
            <el-icon><Document /></el-icon>
            <span>出入库管理</span>
          </el-menu-item>
          <el-menu-item index="inventory">
            <el-icon><Box /></el-icon>
            <span>库存管理</span>
          </el-menu-item>
          <el-menu-item index="suppliers">
            <el-icon><OfficeBuilding /></el-icon>
            <span>客户管理</span>
          </el-menu-item>
          <el-menu-item index="reports">
            <el-icon><DataAnalysis /></el-icon>
            <span>报表分析</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部导航 -->
        <el-header style="background-color: #fff; border-bottom: 1px solid #e8e8e8; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05);">
          <div class="header-left">
            <h2 style="margin: 0; font-size: 20px; color: #303133;">合作社农产品仓储管理系统</h2>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="36" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">管理员</el-avatar>
                <span class="username">超级管理员</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="settings">
                    <el-icon><Setting /></el-icon>设置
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
        <el-main style="background-color: #f5f7fa;">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Box,
  Odometer,
  User,
  Goods,
  Document,
  OfficeBuilding,
  DataAnalysis,
  ArrowDown,
  Setting,
  SwitchButton
} from '@element-plus/icons-vue'

const router = useRouter()
const activeMenu = ref('dashboard')

const handleMenuSelect = (key) => {
  activeMenu.value = key
  router.push(`/${key}`)
}

const handleCommand = (command) => {
  switch (command) {
    case 'logout':
      ElMessage.success('已退出登录')
      break
    case 'profile':
      ElMessage.info('个人中心')
      break
    case 'settings':
      ElMessage.info('设置页面')
      break
  }
}

onMounted(() => {
  // 初始化逻辑
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
}

.logo-container {
  display: flex;
  align-items: center;
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: rgba(64, 158, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  white-space: nowrap;
}

.sidebar-menu {
  border-right: none;
  padding-top: 16px;
}

.sidebar-menu .el-menu-item {
  height: 56px;
  line-height: 56px;
  margin: 4px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(64, 158, 255, 0.1) !important;
}

.sidebar-menu .el-menu-item.is-active {
  background: rgba(64, 158, 255, 0.2) !important;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.user-dropdown:hover {
  background: #f5f7fa;
}

.username {
  margin: 0 8px;
  color: #303133;
  font-weight: 500;
}

.el-header {
  height: 64px !important;
}

.el-main {
  padding: 24px;
}
</style>
