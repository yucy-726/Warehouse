<template>
  <div class="logs">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>📝 操作日志</h3>
            <p class="header-desc">记录所有系统操作，支持审计追溯</p>
          </div>
          <el-button @click="loadData"><el-icon><Refresh /></el-icon>刷新</el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input v-model="searchQuery" placeholder="搜索操作人、模块..." :prefix-icon="Search" clearable style="width: 240px;" />
        <el-select v-model="moduleFilter" placeholder="模块" clearable style="width: 130px;">
          <el-option label="成员管理" value="member" /><el-option label="产品管理" value="product" />
          <el-option label="出入库" value="order" /><el-option label="库存" value="inventory" />
          <el-option label="采购" value="purchase" /><el-option label="系统" value="auth" />
        </el-select>
        <el-select v-model="actionFilter" placeholder="操作" clearable style="width: 110px;">
          <el-option label="新增" value="INSERT" /><el-option label="修改" value="UPDATE" />
          <el-option label="删除" value="DELETE" /><el-option label="登录" value="LOGIN" />
        </el-select>
        <el-button type="primary" @click="currentPage=1"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>

      <el-table :data="pagedData" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="memberName" label="操作人" width="100" />
        <el-table-column prop="module" label="模块" width="110">
          <template #default="scope"><el-tag size="small">{{ moduleLabel(scope.row.module) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="action" label="操作" width="90" align="center">
          <template #default="scope">
            <el-tag :type="{ INSERT: 'success', UPDATE: 'warning', DELETE: 'danger', LOGIN: 'primary', LOGOUT: 'info' }[scope.row.action]" size="small">
              {{ actionLabel(scope.row.action) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetDesc" label="对象" min-width="140" show-overflow-tooltip />
        <el-table-column prop="detail" label="详情" min-width="180" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10,20,50]" :total="filteredData.length" layout="total, sizes, prev, pager, next, jumper" background />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import api from '@/api'

const logs = ref([])
const searchQuery = ref('')
const moduleFilter = ref('')
const actionFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const moduleLabel = (m) => ({ member: '成员管理', product: '产品管理', customer: '客户管理', order: '出入库', inventory: '库存', purchase: '采购', auth: '系统' })[m] || m
const actionLabel = (a) => ({ INSERT: '新增', UPDATE: '修改', DELETE: '删除', LOGIN: '登录', LOGOUT: '登出' })[a] || a

const filteredData = computed(() => {
  let list = logs.value
  if (searchQuery.value) {
    const kw = searchQuery.value.toLowerCase()
    list = list.filter(l => (l.memberName && l.memberName.toLowerCase().includes(kw)) || (l.module && l.module.toLowerCase().includes(kw)))
  }
  if (moduleFilter.value) list = list.filter(l => l.module === moduleFilter.value)
  if (actionFilter.value) list = list.filter(l => l.action === actionFilter.value)
  return list
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const resetSearch = () => { searchQuery.value = ''; moduleFilter.value = ''; actionFilter.value = ''; currentPage.value = 1 }

const loadData = async () => {
  loading.value = true
  try { const data = await api.log.findAll(); logs.value = Array.isArray(data) ? data : [] } catch (e) { console.error(e) } finally { loading.value = false }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.main-card { border: none; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left h3 { margin: 0 0 4px 0; font-size: 18px; }
.header-desc { margin: 0; color: #909399; font-size: 13px; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
