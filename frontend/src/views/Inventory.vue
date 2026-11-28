<template>
  <div class="inventory">
    <el-card shadow="hover" class="inv-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>📦 库存管理</h3>
            <p class="header-desc">查看各批次农产品库存情况，跟踪保质期</p>
          </div>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            手动新增批次
          </el-button>
        </div>
      </template>

      <div class="stats-row">
        <div class="stat-card" v-for="s in stats" :key="s.label" :style="{ background: s.bg }">
          <div class="stat-icon">{{ s.icon }}</div>
          <div class="stat-info">
            <div class="stat-value">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>
      </div>

      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索产品名称、批次号..." :prefix-icon="Search" clearable style="width: 260px;" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 120px;">
          <el-option label="正常" value="正常" />
          <el-option label="预警" value="预警" />
          <el-option label="已出库" value="已出库" />
        </el-select>
        <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <el-table :data="pagedInventory" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="productName" label="产品名称" min-width="140">
          <template #default="scope">
            <div class="product-cell">
              <el-avatar :size="28" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: white;">
                🥬
              </el-avatar>
              <span>{{ scope.row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="90" align="center">
          <template #default="scope">
            <el-tag size="small">{{ scope.row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="batchNo" label="批次号" width="150" />
        <el-table-column prop="quantity" label="库存数量" width="130" align="right">
          <template #default="scope">
            <span :class="{ 'low-stock': isLowStock(scope.row) }">{{ scope.row.quantity }} {{ scope.row.unit || 'kg' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="仓库位置" width="130" />
        <el-table-column prop="produceDate" label="生产日期" width="120" />
        <el-table-column prop="expireDate" label="保质期至" width="120">
          <template #default="scope">
            <span :class="{ 'expire-soon': isExpireSoon(scope.row.expireDate) }">{{ scope.row.expireDate || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '正常' ? 'success' : (scope.row.status === '预警' ? 'warning' : 'info')">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" text @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]" :total="filteredInventory.length"
          layout="total, sizes, prev, pager, next, jumper" background />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="产品" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择产品" filterable style="width: 100%;">
            <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号" prop="batchNo">
          <el-input v-model="form.batchNo" placeholder="如 B202501011234" />
        </el-form-item>
        <el-form-item label="数量(kg)" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="仓库位置">
          <el-input v-model="form.location" placeholder="如 A区-01号库" />
        </el-form-item>
        <el-form-item label="生产日期">
          <el-date-picker v-model="form.produceDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="保质期至">
          <el-date-picker v-model="form.expireDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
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
import api from '../api'

const inventory = ref([])
const productOptions = ref([])
const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const form = reactive({
  id: null, productId: '', batchNo: '', quantity: 0, location: '', produceDate: '', expireDate: ''
})

const rules = {
  productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
  batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

// 动态低库存判断：使用产品安全库存，无则默认 50
const isLowStock = (item) => {
  const product = productOptions.value.find(p => p.id === item.productId)
  const threshold = product?.minStock ? parseFloat(product.minStock) : 50
  return parseFloat(item.quantity) < threshold
}

const stats = computed(() => {
  // 排除已出库记录
  const activeList = inventory.value.filter(i => i.status !== '已出库')
  const totalQty = activeList.reduce((a, b) => a + (parseFloat(b.quantity) || 0), 0)
  const products = new Set(activeList.map(i => i.productId)).size
  const lowStock = activeList.filter(i => isLowStock(i)).length
  return [
    { label: '总批次', value: activeList.length, icon: '📦', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
    { label: '在库产品', value: products, icon: '🥬', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
    { label: '库存总量', value: totalQty.toFixed(0), icon: '⚖️', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
    { label: '库存预警', value: lowStock, icon: '⚠️', bg: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' }
  ]
})

const isExpireSoon = (dateStr) => {
  if (!dateStr) return false
  const now = new Date()
  const expire = new Date(dateStr)
  const diff = (expire - now) / (1000 * 60 * 60 * 24)
  return diff >= 0 && diff < 30
}

const filteredInventory = computed(() => {
  let list = inventory.value
  if (searchQuery.value) {
    const kw = searchQuery.value.toLowerCase()
    list = list.filter(i =>
      (i.productName && i.productName.toLowerCase().includes(kw)) ||
      (i.batchNo && i.batchNo.toLowerCase().includes(kw))
    )
  }
  if (statusFilter.value) list = list.filter(i => i.status === statusFilter.value)
  return list
})

// 客户端分页
const pagedInventory = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredInventory.value.slice(start, start + pageSize.value)
})

const loadAll = async () => {
  loading.value = true
  try {
    const [invData, prodData] = await Promise.all([
      api.inventory.findAll(),
      api.product.findAll()
    ])
    inventory.value = Array.isArray(invData) ? invData : []
    productOptions.value = Array.isArray(prodData) ? prodData : []
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { currentPage.value = 1 }
const resetSearch = () => { searchQuery.value = ''; statusFilter.value = ''; currentPage.value = 1 }

const handleAdd = () => {
  dialogTitle.value = '手动新增批次'
  Object.assign(form, { id: null, productId: '', batchNo: '', quantity: 0, location: '', produceDate: '', expireDate: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑库存'
  Object.assign(form, { ...row, produceDate: row.produceDate ? row.produceDate.substring(0, 10) : '', expireDate: row.expireDate ? row.expireDate.substring(0, 10) : '' })
  dialogVisible.value = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除此库存记录？', '提示', { type: 'warning' }).then(async () => {
    try { await api.inventory.delete(id); ElMessage.success('删除成功'); loadAll() } catch (e) {}
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    if (form.id) {
      await api.inventory.update(form); ElMessage.success('更新成功')
    } else {
      await api.inventory.insert(form); ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadAll()
  } catch (e) {
    // validate 失败或 API 错误
  }
}

onMounted(() => { loadAll() })
</script>

<style scoped>
.inventory { padding: 0; }
.inv-card { border: none; }
.inv-card :deep(.el-card__header) { padding: 20px 24px; border-bottom: 1px solid #f0f0f0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left h3 { margin: 0 0 4px 0; font-size: 18px; font-weight: 600; color: #303133; }
.header-desc { margin: 0; font-size: 13px; color: #909399; }
.stats-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card { padding: 20px; border-radius: 12px; display: flex; align-items: center; gap: 16px; color: white; }
.stat-icon { font-size: 36px; }
.stat-info { display: flex; flex-direction: column; }
.stat-value { font-size: 28px; font-weight: bold; }
.stat-label { font-size: 13px; opacity: 0.9; }
.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 20px; padding: 16px; background: #f5f7fa; border-radius: 8px; flex-wrap: wrap; }
.product-cell { display: flex; align-items: center; gap: 10px; }
.low-stock { color: #f56c6c; font-weight: bold; }
.expire-soon { color: #e6a23c; font-weight: bold; }
.pagination { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f0f0f0; }
</style>
