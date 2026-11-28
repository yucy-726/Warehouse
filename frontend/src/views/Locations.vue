<template>
  <div class="locations">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>🏢 库位管理</h3>
            <p class="header-desc">管理仓库分区、货架和库位编码</p>
          </div>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增库位</el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索库位编码、库区..." :prefix-icon="Search" clearable style="width: 240px;" />
        <el-select v-model="typeFilter" placeholder="类型" clearable style="width: 120px;">
          <el-option label="普通" value="普通" /><el-option label="冷藏" value="冷藏" /><el-option label="恒温" value="恒温" />
        </el-select>
        <el-button type="primary" @click="currentPage = 1"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="searchQuery=''; typeFilter=''; currentPage=1"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <el-table :data="pagedData" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="code" label="库位编码" width="130" />
        <el-table-column prop="zone" label="库区" width="80" align="center" />
        <el-table-column prop="shelf" label="货架" width="80" align="center" />
        <el-table-column prop="level" label="层" width="60" align="center" />
        <el-table-column prop="type" label="类型" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === '冷藏' ? 'info' : (scope.row.type === '恒温' ? 'warning' : 'success')" size="small">{{ scope.row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="容量(kg)" width="100" align="right" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '使用中' ? 'success' : (scope.row.status === '维护中' ? 'warning' : 'info')" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" :close-on-click-modal="false">
      <el-form :model="form" label-width="90px" :rules="rules" ref="formRef">
        <el-form-item label="库位编码" prop="code"><el-input v-model="form.code" placeholder="如 A-01-01" /></el-form-item>
        <el-form-item label="库区" prop="zone"><el-input v-model="form.zone" placeholder="如 A" /></el-form-item>
        <el-form-item label="货架号"><el-input v-model="form.shelf" placeholder="如 01" /></el-form-item>
        <el-form-item label="层号"><el-input v-model="form.level" placeholder="如 01" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width: 100%;"><el-option label="普通" value="普通" /><el-option label="冷藏" value="冷藏" /><el-option label="恒温" value="恒温" /></el-select>
        </el-form-item>
        <el-form-item label="容量(kg)"><el-input-number v-model="form.capacity" :min="0" :precision="2" style="width: 100%;" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%;"><el-option label="空闲" value="空闲" /><el-option label="使用中" value="使用中" /><el-option label="维护中" value="维护中" /></el-select>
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

const locations = ref([])
const searchQuery = ref('')
const typeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增库位')
const formRef = ref(null)

const form = reactive({ id: null, code: '', zone: '', shelf: '', level: '', type: '普通', capacity: null, status: '空闲', remark: '' })
const rules = {
  code: [{ required: true, message: '请输入库位编码', trigger: 'blur' }],
  zone: [{ required: true, message: '请输入库区', trigger: 'blur' }]
}

const filteredData = computed(() => {
  let list = locations.value
  if (searchQuery.value) { const kw = searchQuery.value.toLowerCase(); list = list.filter(l => (l.code && l.code.toLowerCase().includes(kw)) || (l.zone && l.zone.includes(kw))) }
  if (typeFilter.value) list = list.filter(l => l.type === typeFilter.value)
  return list
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const loadData = async () => {
  loading.value = true
  try { const data = await api.location.findAll(); locations.value = Array.isArray(data) ? data : [] } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleAdd = () => { dialogTitle.value = '新增库位'; Object.assign(form, { id: null, code: '', zone: '', shelf: '', level: '', type: '普通', capacity: null, status: '空闲', remark: '' }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑库位'; Object.assign(form, { ...row }); dialogVisible.value = true }

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (form.id) await api.location.update({ ...form })
    else await api.location.insert({ ...form })
    ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
  } catch (e) {}
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await api.location.delete(id); ElMessage.success('删除成功'); loadData()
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
