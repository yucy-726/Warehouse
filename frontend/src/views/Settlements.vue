<template>
  <div class="settlements">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>💰 结算管理</h3>
            <p class="header-desc">管理客户结算和收款记录</p>
          </div>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新建结算</el-button>
        </div>
      </template>

      <div class="stats-row">
        <div class="stat-card" v-for="s in stats" :key="s.label" :style="{ background: s.bg }">
          <div class="stat-icon">{{ s.icon }}</div>
          <div class="stat-info"><div class="stat-value">{{ s.value }}</div><div class="stat-label">{{ s.label }}</div></div>
        </div>
      </div>

      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索结算单号..." :prefix-icon="Search" clearable style="width: 220px;" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 120px;">
          <el-option label="待付款" value="PENDING" /><el-option label="已付款" value="PAID" /><el-option label="已退款" value="REFUNDED" />
        </el-select>
        <el-button type="primary" @click="currentPage=1"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="searchQuery=''; statusFilter=''; currentPage=1"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <el-table :data="pagedData" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="settleNo" label="结算单号" width="190" />
        <el-table-column prop="customerName" label="客户" width="120" />
        <el-table-column prop="amount" label="金额(¥)" width="110" align="right">
          <template #default="scope"><b>¥{{ scope.row.amount }}</b></template>
        </el-table-column>
        <el-table-column prop="method" label="方式" width="90" align="center">
          <template #default="scope"><el-tag size="small">{{ scope.row.method }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="{ PENDING: 'warning', PAID: 'success', REFUNDED: 'danger' }[scope.row.status]" size="small">
              {{ { PENDING: '待付款', PAID: '已付款', REFUNDED: '已退款' }[scope.row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="settleDate" label="结算日期" width="110" />
        <el-table-column prop="memberName" label="经办人" width="100" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="scope">
            <el-button size="small" type="primary" text @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10,20,50]" :total="filteredData.length" layout="total, sizes, prev, pager, next" background />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="580px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="客户" prop="customerId">
          <el-select v-model="form.customerId" placeholder="请选择客户" filterable style="width: 100%;">
            <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额(元)" prop="amount">
          <el-input-number v-model="form.amount" :min="0.01" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="form.method" style="width: 100%;">
            <el-option label="现金" value="现金" /><el-option label="转账" value="转账" />
            <el-option label="微信" value="微信" /><el-option label="支付宝" value="支付宝" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%;">
            <el-option label="待付款" value="PENDING" /><el-option label="已付款" value="PAID" /><el-option label="已退款" value="REFUNDED" />
          </el-select>
        </el-form-item>
        <el-form-item label="结算日期">
          <el-date-picker v-model="form.settleDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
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

const settlements = ref([])
const customerOptions = ref([])
const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新建结算')
const formRef = ref(null)

const form = reactive({ id: null, customerId: '', amount: null, method: '现金', status: 'PENDING', settleDate: '', remark: '' })
const rules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

const stats = computed(() => {
  const list = settlements.value
  return [
    { label: '结算总数', value: list.length, icon: '💰', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
    { label: '待付款', value: list.filter(s => s.status === 'PENDING').length, icon: '⏳', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
    { label: '已付款', value: list.filter(s => s.status === 'PAID').length, icon: '✅', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
    { label: '总金额(¥)', value: list.filter(s => s.status === 'PAID').reduce((a, b) => a + (parseFloat(b.amount) || 0), 0).toFixed(0), icon: '💵', bg: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' }
  ]
})

const filteredData = computed(() => {
  let list = settlements.value
  if (searchQuery.value) { const kw = searchQuery.value.toLowerCase(); list = list.filter(s => s.settleNo && s.settleNo.toLowerCase().includes(kw)) }
  if (statusFilter.value) list = list.filter(s => s.status === statusFilter.value)
  return list
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const loadData = async () => {
  loading.value = true
  try {
    const [settleData, customerData] = await Promise.all([api.settlement.findAll(), api.customer.findAll()])
    settlements.value = Array.isArray(settleData) ? settleData : []
    customerOptions.value = Array.isArray(customerData) ? customerData : []
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleAdd = () => { dialogTitle.value = '新建结算'; Object.assign(form, { id: null, customerId: '', amount: null, method: '现金', status: 'PENDING', settleDate: new Date().toISOString().slice(0, 10), remark: '' }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑结算'; Object.assign(form, { ...row }); dialogVisible.value = true }

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (form.id) await api.settlement.update({ ...form })
    else await api.settlement.insert({ ...form })
    ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
  } catch (e) {}
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await api.settlement.delete(id); ElMessage.success('删除成功'); loadData()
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
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
