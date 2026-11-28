<template>
  <div class="purchases">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>🛒 采购管理</h3>
            <p class="header-desc">管理从供应商采购农产品的全流程</p>
          </div>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新建采购单</el-button>
        </div>
      </template>

      <!-- 统计卡片 -->
      <div class="stats-row">
        <div class="stat-card" v-for="s in stats" :key="s.label" :style="{ background: s.bg }">
          <div class="stat-icon">{{ s.icon }}</div>
          <div class="stat-info">
            <div class="stat-value">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>
      </div>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索单据号、产品..." :prefix-icon="Search" clearable style="width: 220px;" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 120px;">
          <el-option label="待审核" value="PENDING" /><el-option label="已审核" value="APPROVED" />
          <el-option label="已完成" value="DONE" /><el-option label="已取消" value="CANCELLED" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width: 250px;" clearable />
        <el-button type="primary" @click="currentPage = 1"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="pagedData" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="orderNo" label="单据号" width="180" fixed />
        <el-table-column prop="supplierName" label="供应商" width="130" />
        <el-table-column prop="productName" label="产品" width="120" />
        <el-table-column prop="quantity" label="数量(kg)" width="100" align="right" />
        <el-table-column prop="unitPrice" label="单价" width="90" align="right">
          <template #default="scope"><span v-if="scope.row.unitPrice">¥{{ scope.row.unitPrice }}</span><span v-else>-</span></template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="110" align="right">
          <template #default="scope"><b v-if="scope.row.totalAmount">¥{{ scope.row.totalAmount }}</b><span v-else>-</span></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope"><el-tag :type="statusTagType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 'PENDING'" size="small" type="success" text @click="handleApprove(scope.row)">审核</el-button>
            <el-button v-if="scope.row.status === 'APPROVED'" size="small" type="primary" text @click="handleComplete(scope.row)">完成</el-button>
            <el-button v-if="['PENDING','APPROVED'].includes(scope.row.status)" size="small" type="info" text @click="handleCancel(scope.row)">取消</el-button>
            <el-button size="small" type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10,20,50]" :total="filteredData.length" layout="total, sizes, prev, pager, next, jumper" background />
      </div>
    </el-card>

    <!-- 新建对话框 -->
    <el-dialog v-model="dialogVisible" title="新建采购单" width="580px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable style="width: 100%;">
            <el-option v-for="s in supplierOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择产品" filterable style="width: 100%;">
            <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量(kg)" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0.01" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="单价(元)">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="预计到货">
          <el-date-picker v-model="form.expectDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import api from '@/api'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const purchases = ref([])
const supplierOptions = ref([])
const productOptions = ref([])
const searchQuery = ref('')
const statusFilter = ref('')
const dateRange = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)

const form = reactive({ supplierId: '', productId: '', quantity: 1, unitPrice: null, expectDate: '', remark: '' })
const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const statusTagType = (s) => ({ PENDING: 'info', APPROVED: 'warning', DONE: 'success', CANCELLED: 'danger' })[s] || 'info'
const statusLabel = (s) => ({ PENDING: '待审核', APPROVED: '已审核', DONE: '已完成', CANCELLED: '已取消' })[s] || s

const stats = computed(() => {
  const list = purchases.value
  return [
    { label: '采购总数', value: list.length, icon: '🛒', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
    { label: '待审核', value: list.filter(o => o.status === 'PENDING').length, icon: '⏳', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
    { label: '已完成', value: list.filter(o => o.status === 'DONE').length, icon: '✅', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
    { label: '总金额(¥)', value: list.filter(o => o.status === 'DONE').reduce((a, b) => a + (parseFloat(b.totalAmount) || 0), 0).toFixed(0), icon: '💰', bg: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' }
  ]
})

const filteredData = computed(() => {
  let list = purchases.value
  if (searchQuery.value) {
    const kw = searchQuery.value.toLowerCase()
    list = list.filter(o => (o.orderNo && o.orderNo.includes(kw)) || (o.productName && o.productName.includes(kw)))
  }
  if (statusFilter.value) list = list.filter(o => o.status === statusFilter.value)
  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    list = list.filter(o => { const d = o.createTime?.slice(0, 10); return d >= start && d <= end })
  }
  return list
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const resetSearch = () => { searchQuery.value = ''; statusFilter.value = ''; dateRange.value = null; currentPage.value = 1 }

const loadData = async () => {
  loading.value = true
  try {
    const [purchaseData, supplierData, productData] = await Promise.all([
      api.purchase.findAll(),
      api.supplier.findAll(),
      api.product.findAll()
    ])
    purchases.value = Array.isArray(purchaseData) ? purchaseData : []
    supplierOptions.value = Array.isArray(supplierData) ? supplierData : []
    productOptions.value = Array.isArray(productData) ? productData : []
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleAdd = () => {
  Object.assign(form, { supplierId: '', productId: '', quantity: 1, unitPrice: null, expectDate: '', remark: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (form.unitPrice && form.quantity) form.totalAmount = form.unitPrice * form.quantity
    await api.purchase.insert({ ...form })
    ElMessage.success('创建成功')
    dialogVisible.value = false
    loadData()
    authStore.refreshPendingCount()
  } catch (e) { /* 拦截器已提示 */ }
}

const handleApprove = (row) => {
  ElMessageBox.confirm(`审核采购单 ${row.orderNo}？`, '提示', { type: 'warning' }).then(async () => {
    await api.purchase.approve(row.id); ElMessage.success('审核通过'); loadData(); authStore.refreshPendingCount()
  }).catch(() => {})
}

const handleComplete = (row) => {
  ElMessageBox.confirm(`完成采购单 ${row.orderNo}？`, '提示', { type: 'warning' }).then(async () => {
    await api.purchase.complete(row.id); ElMessage.success('已完成'); loadData()
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`取消采购单 ${row.orderNo}？`, '提示', { type: 'warning' }).then(async () => {
    await api.purchase.cancel(row.id); ElMessage.success('已取消'); loadData(); authStore.refreshPendingCount()
  }).catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await api.purchase.delete(id); ElMessage.success('删除成功'); loadData()
  }).catch(() => {})
}

onMounted(() => { loadData() })
</script>

<style scoped>
.main-card { border: none; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left h3 { margin: 0 0 4px 0; font-size: 18px; }
.header-desc { margin: 0; color: #909399; font-size: 13px; }
.stats-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card { padding: 18px; border-radius: 12px; display: flex; align-items: center; gap: 14px; color: white; }
.stat-icon { font-size: 36px; }
.stat-value { font-size: 24px; font-weight: 700; }
.stat-label { font-size: 12px; opacity: 0.9; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
