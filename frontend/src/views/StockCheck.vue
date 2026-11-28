<template>
  <div class="stock-check">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>📋 库存盘点</h3>
            <p class="header-desc">定期盘点库存，核对账面与实物差异</p>
          </div>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新建盘点单</el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索盘点单号..." :prefix-icon="Search" clearable style="width: 220px;" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 120px;">
          <el-option label="草稿" value="DRAFT" /><el-option label="已提交" value="SUBMITTED" /><el-option label="已确认" value="CONFIRMED" />
        </el-select>
        <el-button type="primary" @click="currentPage=1"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="searchQuery=''; statusFilter=''; currentPage=1"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <el-table :data="pagedData" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="checkNo" label="盘点单号" width="190" />
        <el-table-column prop="memberName" label="盘点人" width="100" />
        <el-table-column prop="checkDate" label="盘点日期" width="110" />
        <el-table-column prop="totalDiff" label="总差异(kg)" width="110" align="right">
          <template #default="scope">
            <span :class="parseFloat(scope.row.totalDiff) !== 0 ? 'danger-text' : 'success-text'">{{ scope.row.totalDiff }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="{ DRAFT: 'info', SUBMITTED: 'warning', CONFIRMED: 'success' }[scope.row.status]" size="small">
              {{ { DRAFT: '草稿', SUBMITTED: '已提交', CONFIRMED: '已确认' }[scope.row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 'DRAFT'" size="small" type="success" text @click="handleSubmitCheck(scope.row)">提交</el-button>
            <el-button v-if="scope.row.status === 'SUBMITTED'" size="small" type="primary" text @click="handleConfirm(scope.row)">确认</el-button>
            <el-button v-if="scope.row.status !== 'CONFIRMED'" size="small" type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10,20,50]" :total="filteredData.length" layout="total, sizes, prev, pager, next" background />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建盘点单" width="650px" :close-on-click-modal="false">
      <el-form :model="form" label-width="90px" ref="formRef">
        <el-form-item label="盘点日期">
          <el-date-picker v-model="form.checkDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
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

const checks = ref([])
const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)

const form = reactive({ checkDate: '', remark: '' })

const filteredData = computed(() => {
  let list = checks.value
  if (searchQuery.value) { const kw = searchQuery.value.toLowerCase(); list = list.filter(c => c.checkNo && c.checkNo.toLowerCase().includes(kw)) }
  if (statusFilter.value) list = list.filter(c => c.status === statusFilter.value)
  return list
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const loadData = async () => {
  loading.value = true
  try { const data = await api.stockCheck.findAll(); checks.value = Array.isArray(data) ? data : [] } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleAdd = () => { Object.assign(form, { checkDate: new Date().toISOString().slice(0, 10), remark: '' }); dialogVisible.value = true }

const handleSubmit = async () => {
  try {
    await api.stockCheck.insert({ ...form })
    ElMessage.success('创建成功'); dialogVisible.value = false; loadData()
  } catch (e) {}
}

const handleSubmitCheck = (row) => {
  ElMessageBox.confirm('提交盘点单？提交后不可修改', '提示', { type: 'warning' }).then(async () => {
    await api.stockCheck.submit(row.id); ElMessage.success('已提交'); loadData()
  }).catch(() => {})
}

const handleConfirm = (row) => {
  ElMessageBox.confirm('确认盘点结果？确认后将调账', '提示', { type: 'warning' }).then(async () => {
    await api.stockCheck.confirm(row.id); ElMessage.success('已确认'); loadData()
  }).catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await api.stockCheck.delete(id); ElMessage.success('删除成功'); loadData()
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
.danger-text { color: #f56c6c; font-weight: 600; }
.success-text { color: #67c23a; }
</style>
