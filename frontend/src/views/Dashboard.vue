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

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <el-card shadow="hover" class="stat-card stat-card-1" @click="$router.push('/users')">
        <div class="stat-icon">👥</div>
        <div class="stat-content">
          <div class="stat-value">{{ memberCount }}</div>
          <div class="stat-label">合作社成员</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-card-2" @click="$router.push('/products')">
        <div class="stat-icon">🥬</div>
        <div class="stat-content">
          <div class="stat-value">{{ productCount }}</div>
          <div class="stat-label">农产品种类</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-card-3" @click="$router.push('/inventory')">
        <div class="stat-icon">📦</div>
        <div class="stat-content">
          <div class="stat-value">{{ inventoryCount }}</div>
          <div class="stat-label">库存批次</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-card-4" @click="$router.push('/orders')">
        <div class="stat-icon">📋</div>
        <div class="stat-content">
          <div class="stat-value">{{ orderCount }}</div>
          <div class="stat-label">单据总数</div>
        </div>
      </el-card>
    </div>

    <!-- ECharts 图表 -->
    <div class="charts-grid">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📈 近7天出入库趋势</span>
            <el-tag size="small" type="info">数量 (kg)</el-tag>
          </div>
        </template>
        <EChart :option="trendOption" :height="280" />
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>🥧 库存品类分布</span>
            <el-tag size="small" type="info">按数量</el-tag>
          </div>
        </template>
        <EChart :option="categoryOption" :height="280" />
      </el-card>
    </div>

    <!-- 预警面板 -->
    <div class="alerts-grid" v-if="lowStockItems.length > 0 || expiringItems.length > 0">
      <el-card shadow="hover" class="alert-card" v-if="lowStockItems.length > 0">
        <template #header>
          <div class="card-header">
            <span>⚠️ 低库存预警</span>
            <el-tag type="danger" size="small">{{ lowStockItems.length }} 项</el-tag>
          </div>
        </template>
        <el-table :data="lowStockItems" style="width: 100%" :stripe="true" max-height="200" size="small">
          <el-table-column prop="productName" label="产品" />
          <el-table-column prop="batchNo" label="批次号" width="140" />
          <el-table-column prop="quantity" label="当前库存" width="100" align="right">
            <template #default="scope">
              <span class="danger-text">{{ scope.row.quantity }} kg</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card shadow="hover" class="alert-card alert-card-warning" v-if="expiringItems.length > 0">
        <template #header>
          <div class="card-header">
            <span>🕐 临期预警（7天内）</span>
            <el-tag type="warning" size="small">{{ expiringItems.length }} 项</el-tag>
          </div>
        </template>
        <el-table :data="expiringItems" style="width: 100%" :stripe="true" max-height="200" size="small">
          <el-table-column prop="productName" label="产品" />
          <el-table-column prop="batchNo" label="批次号" width="140" />
          <el-table-column prop="expireDate" label="过期日期" width="110">
            <template #default="scope">
              <span class="warning-text">{{ scope.row.expireDate }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 待处理列表 -->
    <div class="charts-grid">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📥 入库待处理</span>
            <el-tag :type="pendingInCount > 0 ? 'warning' : 'success'" size="small">
              {{ pendingInTotal }} 单待审核
            </el-tag>
          </div>
        </template>
        <el-table :data="pendingInOrders" style="width: 100%" :stripe="true" max-height="260" size="small">
          <el-table-column prop="orderNo" label="单据号" width="160" />
          <el-table-column prop="productName" label="产品" />
          <el-table-column prop="memberName" label="交售成员" width="100" />
          <el-table-column prop="quantity" label="数量(kg)" width="90" align="right" />
          <el-table-column prop="createTime" label="创建时间" width="150" />
        </el-table>
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📤 出库待处理</span>
            <el-tag :type="pendingOutCount > 0 ? 'warning' : 'success'" size="small">
              {{ pendingOutTotal }} 单待审核
            </el-tag>
          </div>
        </template>
        <el-table :data="pendingOutOrders" style="width: 100%" :stripe="true" max-height="260" size="small">
          <el-table-column prop="orderNo" label="单据号" width="160" />
          <el-table-column prop="productName" label="产品" />
          <el-table-column prop="customerName" label="客户" width="100" />
          <el-table-column prop="quantity" label="数量(kg)" width="90" align="right" />
          <el-table-column prop="createTime" label="创建时间" width="150" />
        </el-table>
      </el-card>
    </div>

    <!-- 最近单据 -->
    <el-card shadow="hover" class="orders-card">
      <template #header>
        <div class="card-header">
          <span>🕒 最近单据流转</span>
          <el-button text type="primary" @click="$router.push('/orders')">查看全部 →</el-button>
        </div>
      </template>
      <el-table :data="recentOrders" style="width: 100%" :stripe="true" size="small">
        <el-table-column prop="orderNo" label="单据号" width="160">
          <template #default="scope">
            <span class="order-id">{{ scope.row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="70" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'IN' ? 'success' : 'warning'" effect="dark" size="small">
              {{ scope.row.type === 'IN' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="产品" width="120" />
        <el-table-column label="关联方" min-width="120">
          <template #default="scope">
            {{ scope.row.type === 'IN' ? (scope.row.memberName || '-') : (scope.row.customerName || '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量(kg)" width="90" align="right" />
        <el-table-column prop="totalAmount" label="金额" width="100" align="right">
          <template #default="scope"><b class="amount">¥{{ scope.row.totalAmount }}</b></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="150" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Calendar } from '@element-plus/icons-vue'
import api from '../api'
import EChart from '../components/EChart.vue'

const memberCount = ref(0)
const productCount = ref(0)
const inventoryCount = ref(0)
const orderCount = ref(0)
const pendingInOrders = ref([])
const pendingOutOrders = ref([])
const pendingInTotal = ref(0)
const pendingOutTotal = ref(0)
const recentOrders = ref([])
const lowStockItems = ref([])
const expiringItems = ref([])

const pendingInCount = computed(() => pendingInTotal.value)
const pendingOutCount = computed(() => pendingOutTotal.value)

const statusTagType = (s) => ({ PENDING: 'info', APPROVED: 'warning', DONE: 'success', CANCELLED: 'danger' })[s] || 'info'
const statusLabel = (s) => ({ PENDING: '待审核', APPROVED: '已审核', DONE: '已完成', CANCELLED: '已取消' })[s] || s

const currentDate = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
})

// 近7天出入库趋势图
const trendOption = ref({
  tooltip: { trigger: 'axis' },
  legend: { data: ['入库量', '出库量'], bottom: 0 },
  grid: { left: 50, right: 20, top: 20, bottom: 40 },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value', name: 'kg' },
  series: [
    { name: '入库量', type: 'line', smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#67c23a' }, data: [] },
    { name: '出库量', type: 'line', smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#e6a23c' }, data: [] }
  ]
})

// 品类分布饼图
const categoryOption = ref({
  tooltip: { trigger: 'item', formatter: '{b}: {c} kg ({d}%)' },
  legend: { orient: 'vertical', right: 10, top: 'center' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    center: ['40%', '50%'],
    avoidLabelOverlap: true,
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
    emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
    data: []
  }]
})

const buildCharts = (orders, inventory) => {
  // 近7天趋势
  const days = []
  const inData = []
  const outData = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    const dateStr = `${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`
    const fullStr = d.toISOString().slice(0, 10)
    days.push(dateStr)
    const dayIn = orders.filter(o => o.type === 'IN' && o.status === 'DONE' && o.createTime?.startsWith(fullStr))
    const dayOut = orders.filter(o => o.type === 'OUT' && o.status === 'DONE' && o.createTime?.startsWith(fullStr))
    inData.push(dayIn.reduce((a, b) => a + (parseFloat(b.quantity) || 0), 0))
    outData.push(dayOut.reduce((a, b) => a + (parseFloat(b.quantity) || 0), 0))
  }
  trendOption.value = { ...trendOption.value, xAxis: { type: 'category', data: days }, series: [
    { ...trendOption.value.series[0], data: inData },
    { ...trendOption.value.series[1], data: outData }
  ]}

  // 品类分布
  const catMap = {}
  inventory.filter(i => i.status !== '已出库').forEach(i => {
    const cat = i.category || '其他'
    catMap[cat] = (catMap[cat] || 0) + (parseFloat(i.quantity) || 0)
  })
  const colors = ['#67c23a', '#409eff', '#e6a23c', '#f56c6c', '#909399', '#9b59b6']
  categoryOption.value = {
    ...categoryOption.value,
    series: [{
      ...categoryOption.value.series[0],
      data: Object.entries(catMap).map(([name, value], idx) => ({
        name, value: Math.round(value * 100) / 100,
        itemStyle: { color: colors[idx % colors.length] }
      }))
    }]
  }
}

const loadData = async () => {
  try {
    const [memberData, productData, inventoryData, orderData, lowStockData, expiringData] = await Promise.all([
      api.member.findAll(),
      api.product.findAll(),
      api.inventory.findAll(),
      api.order.findAll(),
      api.inventory.lowStock ? api.inventory.lowStock({ silent: true }).catch(() => []) : Promise.resolve([]),
      api.inventory.expiringSoon ? api.inventory.expiringSoon(7, { silent: true }).catch(() => []) : Promise.resolve([])
    ])
    const members = Array.isArray(memberData) ? memberData : []
    const products = Array.isArray(productData) ? productData : []
    const inventory = Array.isArray(inventoryData) ? inventoryData : []
    const orders = Array.isArray(orderData) ? orderData : []

    memberCount.value = members.length
    productCount.value = products.length
    inventoryCount.value = inventory.filter(i => i.status !== '已出库').length
    orderCount.value = orders.length

    const pendingIn = orders.filter(o => o.type === 'IN' && o.status === 'PENDING')
    const pendingOut = orders.filter(o => o.type === 'OUT' && o.status === 'PENDING')
    pendingInTotal.value = pendingIn.length
    pendingOutTotal.value = pendingOut.length
    pendingInOrders.value = pendingIn.slice(0, 5)
    pendingOutOrders.value = pendingOut.slice(0, 5)
    recentOrders.value = orders.slice(0, 10)

    lowStockItems.value = Array.isArray(lowStockData) ? lowStockData.slice(0, 6) : []
    expiringItems.value = Array.isArray(expiringData) ? expiringData.slice(0, 6) : []

    buildCharts(orders, inventory)
  } catch (e) {
    console.error('Dashboard 数据加载失败', e)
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

.stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 20px; margin-bottom: 24px; }
.stat-card { border: none; cursor: pointer; transition: transform 0.3s ease, box-shadow 0.3s ease; }
.stat-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12) !important; }
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 16px; padding: 20px; border-radius: 12px; }
.stat-card-1 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(64, 158, 255, 0.05) 100%); }
.stat-card-2 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(103, 194, 58, 0.05) 100%); }
.stat-card-3 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(230, 162, 60, 0.1) 0%, rgba(230, 162, 60, 0.05) 100%); }
.stat-card-4 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(245, 108, 108, 0.1) 0%, rgba(245, 108, 108, 0.05) 100%); }
.stat-icon { font-size: 40px; width: 64px; height: 64px; border-radius: 14px; display: flex; align-items: center; justify-content: center; background: rgba(255, 255, 255, 0.9); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.stat-content { flex: 1; }
.stat-value { font-size: 28px; font-weight: 700; color: #303133; line-height: 1; margin-bottom: 6px; }
.stat-label { font-size: 13px; color: #909399; }

.charts-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(420px, 1fr)); gap: 20px; margin-bottom: 24px; }
.alerts-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(420px, 1fr)); gap: 20px; margin-bottom: 24px; }
.alert-card { border: none; }
.alert-card :deep(.el-card__header) { padding: 14px 20px; border-bottom: 1px solid #fef0f0; background: #fef0f0; }
.alert-card-warning :deep(.el-card__header) { border-bottom-color: #fdf6ec; background: #fdf6ec; }
.chart-card, .orders-card { border: none; }
.chart-card :deep(.el-card__header), .orders-card :deep(.el-card__header) { padding: 14px 20px; border-bottom: 1px solid #f0f0f0; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-weight: 600; color: #303133; }

.order-id { font-family: 'Monaco', monospace; color: #409EFF; font-weight: 500; font-size: 12px; }
.amount { font-weight: 600; color: #67c23a; }
.danger-text { color: #f56c6c; font-weight: 600; }
.warning-text { color: #e6a23c; font-weight: 600; }

@media (max-width: 768px) {
  .charts-grid, .alerts-grid, .stats-grid { grid-template-columns: 1fr; }
}
</style>
