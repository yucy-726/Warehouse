<template>
  <div class="orders">
    <el-card shadow="hover" class="orders-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>📋 出入库管理</h3>
            <p class="header-desc">管理入库单和出库单，完成后自动更新库存</p>
          </div>
          <div class="header-actions">
            <el-button type="success" @click="handleAdd('IN')">
              <el-icon><Download /></el-icon>
              新建入库单
            </el-button>
            <el-button type="warning" @click="handleAdd('OUT')">
              <el-icon><Upload /></el-icon>
              新建出库单
            </el-button>
          </div>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索单据号、产品名称..." :prefix-icon="Search" clearable style="width: 260px;" />
        <el-select v-model="typeFilter" placeholder="类型" clearable style="width: 110px;">
          <el-option label="入库" value="IN" />
          <el-option label="出库" value="OUT" />
        </el-select>
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 130px;">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已审核" value="APPROVED" />
          <el-option label="已完成" value="DONE" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px;"
          clearable
        />
        <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <el-table :data="pagedOrders" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="orderNo" label="单据号" width="170" fixed />
        <el-table-column prop="type" label="类型" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'IN' ? 'success' : 'warning'" effect="dark">
              {{ scope.row.type === 'IN' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="产品" width="130" />
        <el-table-column prop="batchNo" label="批次号" width="130" />
        <el-table-column label="关联方" min-width="130">
          <template #default="scope">
            {{ scope.row.type === 'IN' ? (scope.row.memberName || '-') : (scope.row.customerName || '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="110" align="right">
          <template #default="scope">{{ scope.row.quantity }} {{ scope.row.unit || 'kg' }}</template>
        </el-table-column>
        <el-table-column prop="unitPrice" label="单价" width="90" align="right">
          <template #default="scope">¥{{ scope.row.unitPrice }}</template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="100" align="right">
          <template #default="scope"><b>¥{{ scope.row.totalAmount }}</b></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 'PENDING'" size="small" type="success" text @click="handleApprove(scope.row)">
              审核
            </el-button>
            <el-button v-if="scope.row.status === 'APPROVED'" size="small" type="primary" text @click="handleComplete(scope.row)">
              完成
            </el-button>
            <el-button v-if="['PENDING','APPROVED'].includes(scope.row.status)" size="small" type="info" text @click="handleCancel(scope.row)">
              取消
            </el-button>
            <el-button size="small" type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="filteredOrders.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </el-card>

    <!-- 新增单据对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单据类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择" style="width: 100%;" @change="onTypeChange">
                <el-option label="入库单" value="IN" />
                <el-option label="出库单" value="OUT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item v-if="form.type === 'OUT'" label="库存批次" prop="batchNo">
          <el-select v-model="form.batchNo" placeholder="请选择有库存的批次" filterable style="width: 100%;">
            <el-option v-for="b in availableBatches" :key="b.id" :label="`${b.batchNo}（库存 ${b.quantity}）`" :value="b.batchNo" />
          </el-select>
          <div v-if="availableBatches.length === 0" class="batch-empty-tip">该产品暂无可用库存批次，请先在库存中入库</div>
        </el-form-item>
        <el-form-item v-if="form.type === 'IN'" label="批次号">
          <el-input v-model="form.batchNo" placeholder="留空自动生成" />
        </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="产品" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择产品" filterable style="width: 100%;" @change="onProductChange">
            <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === 'IN'" label="交售成员" prop="memberId">
          <el-select v-model="form.memberId" placeholder="请选择合作社成员" filterable style="width: 100%;">
            <el-option v-for="m in memberOptions" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === 'OUT'" label="客户" prop="customerId">
          <el-select v-model="form.customerId" placeholder="请选择客户" filterable style="width: 100%;">
            <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="0.01" :precision="2" :step="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单价(元)" prop="unitPrice">
              <el-input-number v-model="form.unitPrice" :min="0" :precision="2" :step="0.5" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="总金额">
              <el-input :model-value="totalAmount" disabled>
                <template #prepend>¥</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <template v-if="form.type === 'IN'">
          <el-form-item label="入库库位">
            <el-input v-model="form.location" placeholder="如 A区-01号库" />
          </el-form-item>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="生产日期">
                <el-date-picker v-model="form.produceDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="保质期至">
                <el-date-picker v-model="form.expireDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
              </el-form-item>
            </el-col>
          </el-row>
        </template>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注（可选）" />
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
import { Search, Refresh, Download, Upload } from '@element-plus/icons-vue'
import api from '../api'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loadAllAndRefresh = async () => {
  await loadAll()
  authStore.refreshPendingCount()
}

const orders = ref([])
const productOptions = ref([])
const memberOptions = ref([])
const customerOptions = ref([])
const inventoryOptions = ref([])
const searchQuery = ref('')
const typeFilter = ref('')
const statusFilter = ref('')
const dateRange = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const form = reactive({
  id: null, type: 'IN', memberId: '', customerId: '', productId: '',
  batchNo: '', quantity: 1, unitPrice: 0, location: '', produceDate: '', expireDate: '', remark: ''
})

const rules = computed(() => ({
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
  quantity: [
    { required: true, message: '请输入数量', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '数量必须大于0', trigger: 'blur' }
  ],
  // 入库单：必须选择交售成员；批次可留空（自动生成）
  ...(form.type === 'IN' ? {
    memberId: [{ required: true, message: '请选择交售成员', trigger: 'change' }]
  } : {}),
  // 出库单：必须选择客户 + 必须选择有库存的批次
  ...(form.type === 'OUT' ? {
    customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
    batchNo: [{ required: true, message: '请选择库存批次', trigger: 'change' }]
  } : {})
}))

// 当前产品下有库存的批次（出库用）
const availableBatches = computed(() => {
  if (!form.productId) return []
  return inventoryOptions.value.filter(
    b => b.productId === form.productId && parseFloat(b.quantity) > 0 && b.status !== '已出库'
  )
})

const totalAmount = computed(() => {
  const q = parseFloat(form.quantity) || 0
  const p = parseFloat(form.unitPrice) || 0
  return (q * p).toFixed(2)
})

const statusTagType = (s) => ({ PENDING: 'info', APPROVED: 'warning', DONE: 'success', CANCELLED: 'danger' })[s] || 'info'
const statusLabel = (s) => ({ PENDING: '待审核', APPROVED: '已审核', DONE: '已完成', CANCELLED: '已取消' })[s] || s

const filteredOrders = computed(() => {
  let list = orders.value
  if (searchQuery.value) {
    const kw = searchQuery.value.toLowerCase()
    list = list.filter(o =>
      (o.orderNo && o.orderNo.toLowerCase().includes(kw)) ||
      (o.productName && o.productName.toLowerCase().includes(kw)) ||
      (o.batchNo && o.batchNo.toLowerCase().includes(kw))
    )
  }
  if (typeFilter.value) list = list.filter(o => o.type === typeFilter.value)
  if (statusFilter.value) list = list.filter(o => o.status === statusFilter.value)
  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    list = list.filter(o => {
      const d = o.createTime?.slice(0, 10)
      return d >= start && d <= end
    })
  }
  return list
})

// 客户端分页
const pagedOrders = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredOrders.value.slice(start, start + pageSize.value)
})

const loadAll = async () => {
  loading.value = true
  try {
    const [orderData, productData, memberData, customerData, inventoryData] = await Promise.all([
      api.order.findAll(),
      api.product.findAll(),
      api.member.findAll(),
      api.customer.findAll(),
      api.inventory.findAll()
    ])
    orders.value = Array.isArray(orderData) ? orderData : []
    productOptions.value = Array.isArray(productData) ? productData : []
    memberOptions.value = Array.isArray(memberData) ? memberData : []
    customerOptions.value = Array.isArray(customerData) ? customerData : []
    inventoryOptions.value = Array.isArray(inventoryData) ? inventoryData : []
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { currentPage.value = 1 }
const resetSearch = () => { searchQuery.value = ''; typeFilter.value = ''; statusFilter.value = ''; dateRange.value = null; currentPage.value = 1 }

const handleAdd = (type) => {
  dialogTitle.value = type === 'IN' ? '新建入库单' : '新建出库单'
  Object.assign(form, {
    id: null, type, memberId: '', customerId: '', productId: '',
    batchNo: '', quantity: 1, unitPrice: 0,
    location: '', produceDate: '', expireDate: '', remark: ''
  })
  dialogVisible.value = true
}

const onTypeChange = () => {
  form.batchNo = ''
  form.memberId = ''
  form.customerId = ''
  if (formRef.value) {
    formRef.value.clearValidate(['batchNo', 'memberId', 'customerId'])
  }
}

const onProductChange = () => {
  form.batchNo = ''
}

const handleApprove = (row) => {
  ElMessageBox.confirm(`审核通过单据 ${row.orderNo}？`, '提示', { type: 'warning' }).then(async () => {
    try { await api.order.approve(row.id); ElMessage.success('审核通过'); loadAllAndRefresh() } catch (e) {}
  }).catch(() => {})
}

const handleComplete = (row) => {
  ElMessageBox.confirm(`完成单据 ${row.orderNo}？执行后将${row.type === 'IN' ? '增加' : '减少'}库存！`, '提示', { type: 'warning' }).then(async () => {
    try { await api.order.complete(row.id); ElMessage.success('操作成功，库存已更新'); loadAllAndRefresh() } catch (e) {}
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`取消单据 ${row.orderNo}？`, '提示', { type: 'warning' }).then(async () => {
    try { await api.order.cancel(row.id); ElMessage.success('已取消'); loadAllAndRefresh() } catch (e) {}
  }).catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除此单据？', '提示', { type: 'warning' }).then(async () => {
    try { await api.order.delete(id); ElMessage.success('删除成功'); loadAllAndRefresh() } catch (e) {}
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    await api.order.insert({ ...form, totalAmount: parseFloat(totalAmount.value) || 0 })
    ElMessage.success('单据创建成功')
    dialogVisible.value = false
    loadAll()
  } catch (error) {
    // validate 失败或 API 错误
  }
}

onMounted(() => { loadAll() })
</script>

<style scoped>
.orders { padding: 0; }
.orders-card { border: none; }
.orders-card :deep(.el-card__header) { padding: 20px 24px; border-bottom: 1px solid #f0f0f0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left h3 { margin: 0 0 4px 0; font-size: 18px; font-weight: 600; color: #303133; }
.header-desc { margin: 0; font-size: 13px; color: #909399; }
.header-actions { display: flex; gap: 10px; }
.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 20px; padding: 16px; background: #f5f7fa; border-radius: 8px; flex-wrap: wrap; }
.pagination { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f0f0f0; }
.batch-empty-tip { font-size: 12px; color: #e6a23c; line-height: 1.6; }
</style>
