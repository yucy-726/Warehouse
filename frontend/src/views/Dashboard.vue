<template>
  <div class="dashboard">
    <el-card shadow="hover" class="welcome-card">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>🌾 合作社农产品仓储管理系统</h2>
          <p>今日数据概览 · 实时掌握入库出库与库存动态</p>
        </div>
        <div class="welcome-date">
          <el-icon><Calendar /></el-icon>
          {{ currentDate }}
        </div>
      </div>
    </el-card>

    <div class="stats-grid">
      <el-card shadow="hover" class="stat-card stat-card-1">
        <div class="stat-icon">👥</div>
        <div class="stat-content">
          <div class="stat-value">{{ memberCount }}</div>
          <div class="stat-label">合作社成员</div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card stat-card-2">
        <div class="stat-icon">🥬</div>
        <div class="stat-content">
          <div class="stat-value">{{ productCount }}</div>
          <div class="stat-label">农产品种类</div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card stat-card-3">
        <div class="stat-icon">📦</div>
        <div class="stat-content">
          <div class="stat-value">{{ inventoryCount }}</div>
          <div class="stat-label">库存批次</div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card stat-card-4">
        <div class="stat-icon">📋</div>
        <div class="stat-content">
          <div class="stat-value">{{ orderCount }}</div>
          <div class="stat-label">单据总数</div>
        </div>
      </el-card>
    </div>

    <div class="charts-grid">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📥 入库待处理</span>
            <el-tag :type="pendingInCount > 0 ? 'warning' : 'success'" size="small">
              {{ pendingInCount }} 单待审核
            </el-tag>
          </div>
        </template>
        <el-table :data="pendingInOrders" style="width: 100%" :stripe="true" max-height="300">
          <el-table-column prop="orderNo" label="单据号" width="170" />
          <el-table-column prop="productName" label="产品" />
          <el-table-column prop="memberName" label="交售成员" />
          <el-table-column prop="quantity" label="数量(kg)" width="90" align="right" />
          <el-table-column prop="createTime" label="创建时间" width="160" />
        </el-table>
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📤 出库待处理</span>
            <el-tag :type="pendingOutCount > 0 ? 'warning' : 'success'" size="small">
              {{ pendingOutCount }} 单待审核
            </el-tag>
          </div>
        </template>
        <el-table :data="pendingOutOrders" style="width: 100%" :stripe="true" max-height="300">
          <el-table-column prop="orderNo" label="单据号" width="170" />
          <el-table-column prop="productName" label="产品" />
          <el-table-column prop="customerName" label="客户" />
          <el-table-column prop="quantity" label="数量(kg)" width="90" align="right" />
          <el-table-column prop="createTime" label="创建时间" width="160" />
        </el-table>
      </el-card>
    </div>

    <el-card shadow="hover" class="orders-card">
      <template #header>
        <div class="card-header">
          <span>🕒 最近单据流转</span>
        </div>
      </template>
      <el-table :data="recentOrders" style="width: 100%" :stripe="true">
        <el-table-column prop="orderNo" label="单据号" width="170">
          <template #default="scope">
            <span class="order-id">{{ scope.row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'IN' ? 'success' : 'warning'" effect="dark" size="small">
              {{ scope.row.type === 'IN' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="产品" width="120" />
        <el-table-column label="关联方" min-width="130">
          <template #default="scope">
            {{ scope.row.type === 'IN' ? (scope.row.memberName || '-') : (scope.row.customerName || '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量(kg)" width="100" align="right" />
        <el-table-column prop="totalAmount" label="金额" width="110" align="right">
          <template #default="scope"><b class="amount">¥{{ scope.row.totalAmount }}</b></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Calendar } from '@element-plus/icons-vue'
import api from '../api'

const memberCount = ref(0)
const productCount = ref(0)
const inventoryCount = ref(0)
const orderCount = ref(0)
const pendingInOrders = ref([])
const pendingOutOrders = ref([])
const recentOrders = ref([])

const pendingInCount = computed(() => pendingInOrders.value.length)
const pendingOutCount = computed(() => pendingOutOrders.value.length)

const statusTagType = (s) => ({ PENDING: 'info', APPROVED: 'warning', DONE: 'success', CANCELLED: 'danger' })[s] || 'info'
const statusLabel = (s) => ({ PENDING: '待审核', APPROVED: '已审核', DONE: '已完成', CANCELLED: '已取消' })[s] || s

const currentDate = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
})

const loadData = async () => {
  try {
    const [memberData, productData, inventoryData, orderData] = await Promise.all([
      api.member.findAll(),
      api.product.findAll(),
      api.inventory.findAll(),
      api.order.findAll()
    ])
    const members = Array.isArray(memberData) ? memberData : []
    const products = Array.isArray(productData) ? productData : []
    const inventory = Array.isArray(inventoryData) ? inventoryData : []
    const orders = Array.isArray(orderData) ? orderData : []

    memberCount.value = members.length
    productCount.value = products.length
    inventoryCount.value = inventory.length
    orderCount.value = orders.length

    pendingInOrders.value = orders.filter(o => o.type === 'IN' && o.status === 'PENDING').slice(0, 5)
    pendingOutOrders.value = orders.filter(o => o.type === 'OUT' && o.status === 'PENDING').slice(0, 5)
    recentOrders.value = orders.slice(0, 10)
  } catch (e) {
    console.error('Dashboard 数据加载失败（后端可能未启动）', e)
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.dashboard { padding: 0; }

.welcome-card { margin-bottom: 24px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; color: #fff; }
.welcome-card :deep(.el-card__body) { padding: 24px; }
.welcome-content { display: flex; justify-content: space-between; align-items: center; }
.welcome-text h2 { margin: 0 0 8px 0; font-size: 24px; font-weight: 600; }
.welcome-text p { margin: 0; opacity: 0.9; font-size: 14px; }
.welcome-date { display: flex; align-items: center; gap: 8px; font-size: 14px; opacity: 0.9; }

.stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 20px; margin-bottom: 24px; }
.stat-card { border: none; transition: transform 0.3s ease, box-shadow 0.3s ease; }
.stat-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12) !important; }
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 20px; padding: 24px; border-radius: 12px; }

.stat-card-1 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(64, 158, 255, 0.05) 100%); }
.stat-card-2 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(103, 194, 58, 0.05) 100%); }
.stat-card-3 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(230, 162, 60, 0.1) 0%, rgba(230, 162, 60, 0.05) 100%); }
.stat-card-4 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(245, 108, 108, 0.1) 0%, rgba(245, 108, 108, 0.05) 100%); }

.stat-icon { font-size: 48px; width: 72px; height: 72px; border-radius: 16px; display: flex; align-items: center; justify-content: center; background: rgba(255, 255, 255, 0.9); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.stat-content { flex: 1; }
.stat-value { font-size: 32px; font-weight: 700; color: #303133; line-height: 1; margin-bottom: 8px; }
.stat-label { font-size: 14px; color: #909399; }

.charts-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(420px, 1fr)); gap: 20px; margin-bottom: 24px; }
.chart-card, .orders-card { border: none; }
.chart-card :deep(.el-card__header), .orders-card :deep(.el-card__header) { padding: 16px 20px; border-bottom: 1px solid #f0f0f0; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-weight: 600; color: #303133; }

.order-id { font-family: 'Monaco', monospace; color: #409EFF; font-weight: 500; }
.amount { font-weight: 600; color: #67c23a; }

@media (max-width: 768px) {
  .charts-grid { grid-template-columns: 1fr; }
  .stats-grid { grid-template-columns: 1fr; }
}
</style>
