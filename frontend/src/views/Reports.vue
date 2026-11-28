<template>
  <div class="reports">
    <el-card shadow="hover" class="welcome-card">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>📊 合作社经营报表</h2>
          <p>成员、农产品、库存与出入库数据汇总分析</p>
        </div>
        <div class="welcome-date" @click="loadData">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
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
        <div class="stat-icon">🏢</div>
        <div class="stat-content">
          <div class="stat-value">{{ customerCount }}</div>
          <div class="stat-label">客户数</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-card-4">
        <div class="stat-icon">⚖️</div>
        <div class="stat-content">
          <div class="stat-value">{{ totalInventory }}</div>
          <div class="stat-label">库存总量 (kg)</div>
        </div>
      </el-card>
    </div>

    <!-- ECharts 图表 -->
    <div class="charts-grid">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📊 各产品库存分布</span>
            <el-tag size="small" type="info">按数量 (kg)</el-tag>
          </div>
        </template>
        <EChart :option="stockBarOption" :height="300" />
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>🥧 品类库存占比</span>
            <el-tag size="small" type="info">按数量</el-tag>
          </div>
        </template>
        <EChart :option="categoryPieOption" :height="300" />
      </el-card>
    </div>

    <div class="charts-grid">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📋 出入库对比</span>
            <el-tag size="small">已完成单据</el-tag>
          </div>
        </template>
        <EChart :option="orderCompareOption" :height="280" />
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>💰 出入库金额对比</span>
            <el-tag size="small">已完成单据</el-tag>
          </div>
        </template>
        <EChart :option="amountCompareOption" :height="280" />
      </el-card>
    </div>

    <!-- 数据表格 -->
    <div class="charts-grid">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📦 各产品库存汇总</span>
            <el-tag size="small">按批次汇总</el-tag>
          </div>
        </template>
        <el-table :data="inventorySummary" style="width: 100%" :stripe="true" max-height="320" size="small">
          <el-table-column prop="productName" label="产品名称" />
          <el-table-column prop="category" label="品类" width="90" align="center">
            <template #default="scope"><el-tag size="small">{{ scope.row.category }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="batches" label="批次" width="70" align="center" />
          <el-table-column prop="quantity" label="库存量(kg)" width="110" align="right" />
        </el-table>
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>📋 出入库单据统计</span>
            <el-tag size="small">已完成</el-tag>
          </div>
        </template>
        <el-table :data="orderStats" style="width: 100%" :stripe="true" max-height="320" size="small">
          <el-table-column prop="type" label="类型" width="80" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.type === '入库' ? 'success' : 'warning'" effect="dark">{{ scope.row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="count" label="单数" width="80" align="center" />
          <el-table-column prop="quantity" label="总量(kg)" width="110" align="right" />
          <el-table-column prop="amount" label="总金额(¥)" align="right" />
        </el-table>
      </el-card>
    </div>

    <el-card shadow="hover" class="chart-card">
      <template #header>
        <div class="card-header">
          <span>🧺 农产品品类与认证分布</span>
          <el-tag size="small">经营结构</el-tag>
        </div>
      </template>
      <el-table :data="categoryStats" style="width: 100%" :stripe="true" size="small">
        <el-table-column prop="category" label="品类" />
        <el-table-column prop="count" label="品种数" width="100" align="center" />
        <el-table-column label="认证标签" min-width="240">
          <template #default="scope">
            <el-tag v-for="c in scope.row.certifications" :key="c" size="small"
              :type="c === '有机' ? 'success' : (c === '绿色' ? 'warning' : (c === '无公害' ? 'primary' : 'info'))"
              style="margin-right: 6px;">{{ c }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import api from '../api'
import EChart from '../components/EChart.vue'

const memberCount = ref(0)
const productCount = ref(0)
const customerCount = ref(0)
const totalInventory = ref(0)
const inventorySummary = ref([])
const orderStats = ref([])
const categoryStats = ref([])

// 各产品库存柱状图
const stockBarOption = ref({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 80, right: 20, top: 20, bottom: 40 },
  xAxis: { type: 'value', name: 'kg' },
  yAxis: { type: 'category', data: [] },
  series: [{ type: 'bar', barWidth: 20, itemStyle: { color: '#409eff', borderRadius: [0, 4, 4, 0] }, data: [] }]
})

// 品类饼图
const categoryPieOption = ref({
  tooltip: { trigger: 'item', formatter: '{b}: {c} kg ({d}%)' },
  legend: { orient: 'vertical', right: 10, top: 'center' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    center: ['40%', '50%'],
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
    emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
    data: []
  }]
})

// 出入库对比图
const orderCompareOption = ref({
  tooltip: { trigger: 'axis' },
  legend: { data: ['入库单数', '出库单数'], bottom: 0 },
  grid: { left: 50, right: 20, top: 20, bottom: 40 },
  xAxis: { type: 'category', data: ['入库', '出库'] },
  yAxis: { type: 'value', name: '单数' },
  series: [
    { name: '入库单数', type: 'bar', barWidth: 40, itemStyle: { color: '#67c23a', borderRadius: [4, 4, 0, 0] }, data: [] },
    { name: '出库单数', type: 'bar', barWidth: 40, itemStyle: { color: '#e6a23c', borderRadius: [4, 4, 0, 0] }, data: [] }
  ]
})

// 金额对比图
const amountCompareOption = ref({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, formatter: '{b}: ¥{c}' },
  grid: { left: 80, right: 20, top: 20, bottom: 40 },
  xAxis: { type: 'value', name: '¥' },
  yAxis: { type: 'category', data: ['入库金额', '出库金额'] },
  series: [{
    type: 'bar', barWidth: 28,
    itemStyle: { borderRadius: [0, 4, 4, 0] },
    label: { show: true, position: 'right', formatter: '¥{c}' },
    data: [
      { value: 0, itemStyle: { color: '#67c23a' } },
      { value: 0, itemStyle: { color: '#e6a23c' } }
    ]
  }]
})

const loadData = async () => {
  try {
    const [memberData, productData, customerData, inventoryData, orderData] = await Promise.all([
      api.member.findAll(),
      api.product.findAll(),
      api.customer.findAll(),
      api.inventory.findAll(),
      api.order.findAll()
    ])
    const members = Array.isArray(memberData) ? memberData : []
    const products = Array.isArray(productData) ? productData : []
    const customers = Array.isArray(customerData) ? customerData : []
    const inventory = Array.isArray(inventoryData) ? inventoryData : []
    const orders = Array.isArray(orderData) ? orderData : []

    memberCount.value = members.length
    productCount.value = products.length
    customerCount.value = customers.length

    // 排除已出库批次统计总量
    const activeInv = inventory.filter(i => i.status !== '已出库')
    totalInventory.value = activeInv.reduce((a, b) => a + (parseFloat(b.quantity) || 0), 0).toFixed(0)

    // 各产品库存汇总
    const map = {}
    activeInv.forEach(i => {
      if (!map[i.productId]) {
        map[i.productId] = { productId: i.productId, productName: i.productName, category: i.category, quantity: 0, batches: 0 }
      }
      map[i.productId].quantity += parseFloat(i.quantity) || 0
      map[i.productId].batches += 1
    })
    const summary = Object.values(map).sort((a, b) => b.quantity - a.quantity)
    inventorySummary.value = summary

    // 库存柱状图
    stockBarOption.value = {
      ...stockBarOption.value,
      yAxis: { type: 'category', data: summary.map(s => s.productName).reverse() },
      series: [{ ...stockBarOption.value.series[0], data: summary.map(s => Math.round(s.quantity * 100) / 100).reverse() }]
    }

    // 品类饼图
    const catMap = {}
    activeInv.forEach(i => {
      const cat = i.category || '其他'
      catMap[cat] = (catMap[cat] || 0) + (parseFloat(i.quantity) || 0)
    })
    const colors = ['#67c23a', '#409eff', '#e6a23c', '#f56c6c', '#909399', '#9b59b6']
    categoryPieOption.value = {
      ...categoryPieOption.value,
      series: [{
        ...categoryPieOption.value.series[0],
        data: Object.entries(catMap).map(([name, value], idx) => ({
          name, value: Math.round(value * 100) / 100,
          itemStyle: { color: colors[idx % colors.length] }
        }))
      }]
    }

    // 已完成单据统计
    const done = orders.filter(o => o.status === 'DONE')
    const sum = (list, field) => list.reduce((acc, o) => acc + (parseFloat(o[field]) || 0), 0)
    const doneIn = done.filter(o => o.type === 'IN')
    const doneOut = done.filter(o => o.type === 'OUT')
    orderStats.value = [
      { type: '入库', count: doneIn.length, quantity: sum(doneIn, 'quantity'), amount: sum(doneIn, 'totalAmount').toFixed(2) },
      { type: '出库', count: doneOut.length, quantity: sum(doneOut, 'quantity'), amount: sum(doneOut, 'totalAmount').toFixed(2) }
    ]

    // 出入库对比图
    orderCompareOption.value = {
      ...orderCompareOption.value,
      series: [
        { ...orderCompareOption.value.series[0], data: [doneIn.length, 0] },
        { ...orderCompareOption.value.series[1], data: [0, doneOut.length] }
      ]
    }

    // 金额对比图
    amountCompareOption.value = {
      ...amountCompareOption.value,
      series: [{
        ...amountCompareOption.value.series[0],
        data: [
          { value: Math.round(sum(doneIn, 'totalAmount') * 100) / 100, itemStyle: { color: '#67c23a' } },
          { value: Math.round(sum(doneOut, 'totalAmount') * 100) / 100, itemStyle: { color: '#e6a23c' } }
        ]
      }]
    }

    // 品类统计
    const certMap = {}
    products.forEach(p => {
      if (!certMap[p.category]) certMap[p.category] = { category: p.category, count: 0, certifications: [] }
      certMap[p.category].count += 1
      if (p.certification && !certMap[p.category].certifications.includes(p.certification)) {
        certMap[p.category].certifications.push(p.certification)
      }
    })
    categoryStats.value = Object.values(certMap)
  } catch (e) {
    ElMessage.error('报表数据加载失败（后端可能未启动）')
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.reports { padding: 0; }
.welcome-card { margin-bottom: 24px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; color: #fff; }
.welcome-card :deep(.el-card__body) { padding: 24px; }
.welcome-content { display: flex; justify-content: space-between; align-items: center; }
.welcome-text h2 { margin: 0 0 8px 0; font-size: 24px; font-weight: 600; }
.welcome-text p { margin: 0; opacity: 0.9; font-size: 14px; }
.welcome-date { display: flex; align-items: center; gap: 8px; font-size: 14px; opacity: 0.9; cursor: pointer; }

.stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 20px; margin-bottom: 24px; }
.stat-card { border: none; transition: transform 0.3s ease, box-shadow 0.3s ease; }
.stat-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12) !important; }
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 16px; padding: 20px; border-radius: 12px; }
.stat-card-1 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(64,158,255,0.1) 0%, rgba(64,158,255,0.05) 100%); }
.stat-card-2 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(103,194,58,0.1) 0%, rgba(103,194,58,0.05) 100%); }
.stat-card-3 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(230,162,60,0.1) 0%, rgba(230,162,60,0.05) 100%); }
.stat-card-4 :deep(.el-card__body) { background: linear-gradient(135deg, rgba(245,108,108,0.1) 0%, rgba(245,108,108,0.05) 100%); }
.stat-icon { font-size: 40px; width: 60px; height: 60px; border-radius: 14px; display: flex; align-items: center; justify-content: center; background: rgba(255,255,255,0.9); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.stat-content { flex: 1; }
.stat-value { font-size: 28px; font-weight: 700; color: #303133; line-height: 1; margin-bottom: 6px; }
.stat-label { font-size: 13px; color: #909399; }

.charts-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(420px, 1fr)); gap: 20px; margin-bottom: 24px; }
.chart-card { border: none; }
.chart-card :deep(.el-card__header) { padding: 14px 20px; border-bottom: 1px solid #f0f0f0; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-weight: 600; color: #303133; }

@media (max-width: 768px) {
  .charts-grid { grid-template-columns: 1fr; }
  .stats-grid { grid-template-columns: 1fr; }
}
</style>
