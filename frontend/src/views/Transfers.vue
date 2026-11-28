<template>
  <div class="transfers">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>🔄 调拨管理</h3>
            <p class="header-desc">管理库位之间的库存调拨</p>
          </div>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新建调拨单</el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索调拨单号..." :prefix-icon="Search" clearable style="width: 220px;" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 120px;">
          <el-option label="待审核" value="PENDING" /><el-option label="已完成" value="DONE" /><el-option label="已取消" value="CANCELLED" />
        </el-select>
        <el-button type="primary" @click="currentPage=1"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="searchQuery=''; statusFilter=''; currentPage=1"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <el-table :data="pagedData" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="transferNo" label="调拨单号" width="180" />
        <el-table-column prop="productName" label="产品" width="120" />
        <el-table-column prop="batchNo" label="批次号" width="130" />
        <el-table-column prop="fromLocationCode" label="调出库位" width="110" />
        <el-table-column prop="toLocationCode" label="调入库位" width="110" />
        <el-table-column prop="quantity" label="数量(kg)" width="100" align="right" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="{ PENDING: 'info', DONE: 'success', CANCELLED: 'danger' }[scope.row.status]" size="small">
              {{ { PENDING: '待审核', DONE: '已完成', CANCELLED: '已取消' }[scope.row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 'PENDING'" size="small" type="success" text @click="handleApprove(scope.row)">审核</el-button>
            <el-button v-if="scope.row.status === 'PENDING'" size="small" type="info" text @click="handleCancel(scope.row)">取消</el-button>
            <el-button v-if="scope.row.status !== 'DONE'" size="small" type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10,20,50]" :total="filteredData.length" layout="total, sizes, prev, pager, next" background />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建调拨单" width="580px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="产品" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择产品" filterable style="width: 100%;">
            <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号"><el-input v-model="form.batchNo" placeholder="批次号（可选）" /></el-form-item>
        <el-form-item label="调出库位" prop="fromLocationId">
          <el-select v-model="form.fromLocationId" placeholder="选择调出库位" style="width: 100%;">
            <el-option v-for="l in locationOptions" :key="l.id" :label="l.code" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="调入库位" prop="toLocationId">
          <el-select v-model="form.toLocationId" placeholder="选择调入库位" style="width: 100%;">
            <el-option v-for="l in locationOptions" :key="l.id" :label="l.code" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量(kg)" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0.01" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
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

const transfers = ref([])
const productOptions = ref([])
const locationOptions = ref([])
const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)

const form = reactive({ productId: '', batchNo: '', fromLocationId: '', toLocationId: '', quantity: 1, remark: '' })
const rules = {
  productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
  fromLocationId: [{ required: true, message: '请选择调出库位', trigger: 'change' }],
  toLocationId: [{ required: true, message: '请选择调入库位', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const filteredData = computed(() => {
  let list = transfers.value
  if (searchQuery.value) { const kw = searchQuery.value.toLowerCase(); list = list.filter(t => t.transferNo && t.transferNo.toLowerCase().includes(kw)) }
  if (statusFilter.value) list = list.filter(t => t.status === statusFilter.value)
  return list
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const loadData = async () => {
  loading.value = true
  try {
    const [transferData, productData, locationData] = await Promise.all([
      api.stockTransfer.findAll(), api.product.findAll(), api.location.findAll()
    ])
    transfers.value = Array.isArray(transferData) ? transferData : []
    productOptions.value = Array.isArray(productData) ? productData : []
    locationOptions.value = Array.isArray(locationData) ? locationData : []
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleAdd = () => { Object.assign(form, { productId: '', batchNo: '', fromLocationId: '', toLocationId: '', quantity: 1, remark: '' }); dialogVisible.value = true }

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await api.stockTransfer.insert({ ...form })
    ElMessage.success('创建成功'); dialogVisible.value = false; loadData()
  } catch (e) {}
}

const handleApprove = (row) => {
  ElMessageBox.confirm(`审核调拨单 ${row.transferNo}？`, '提示', { type: 'warning' }).then(async () => {
    await api.stockTransfer.approve(row.id); ElMessage.success('审核通过'); loadData()
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`取消调拨单 ${row.transferNo}？`, '提示', { type: 'warning' }).then(async () => {
    await api.stockTransfer.cancel(row.id); ElMessage.success('已取消'); loadData()
  }).catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await api.stockTransfer.delete(id); ElMessage.success('删除成功'); loadData()
  }).catch(() => {})
}

onMounted(() => { loadData() })
</script>

<style scoped>
.main-card { border: none; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left h3 { margin: 0 0 4px 0; font-size: 18px; }
.header-desc { margin: 0; color: #909399; font-size: 13px; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
