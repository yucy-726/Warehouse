<template>
  <div class="notifications">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>🔔 系统通知</h3>
            <p class="header-desc">库存预警、待审核提醒等系统消息</p>
          </div>
          <div>
            <el-button @click="handleMarkAllRead"><el-icon><Check /></el-icon>全部已读</el-button>
            <el-button @click="loadData"><el-icon><Refresh /></el-icon>刷新</el-button>
          </div>
        </div>
      </template>

      <div class="search-bar">
        <el-select v-model="typeFilter" placeholder="类型" clearable style="width: 150px;">
          <el-option label="低库存预警" value="LOW_STOCK" /><el-option label="临期预警" value="EXPIRE_SOON" />
          <el-option label="待审核" value="ORDER_PENDING" /><el-option label="系统消息" value="SYSTEM" />
        </el-select>
        <el-select v-model="levelFilter" placeholder="级别" clearable style="width: 110px;">
          <el-option label="信息" value="INFO" /><el-option label="警告" value="WARNING" /><el-option label="严重" value="CRITICAL" />
        </el-select>
        <el-select v-model="readFilter" placeholder="阅读状态" clearable style="width: 110px;">
          <el-option label="未读" :value="0" /><el-option label="已读" :value="1" />
        </el-select>
      </div>

      <el-table :data="pagedData" style="width: 100%" :stripe="true" v-loading="loading">
        <el-table-column label="级别" width="80" align="center">
          <template #default="scope">
            <el-tag :type="{ INFO: 'info', WARNING: 'warning', CRITICAL: 'danger' }[scope.row.level]" size="small">
              {{ { INFO: '信息', WARNING: '警告', CRITICAL: '严重' }[scope.row.level] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="250" show-overflow-tooltip />
        <el-table-column label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.isRead" type="info" size="small">已读</el-tag>
            <el-tag v-else type="danger" size="small">未读</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button v-if="!scope.row.isRead" size="small" type="primary" text @click="handleRead(scope.row)">标记已读</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10,20,50]" :total="filteredData.length" layout="total, sizes, prev, pager, next" background />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Refresh } from '@element-plus/icons-vue'
import api from '@/api'

const notifications = ref([])
const typeFilter = ref('')
const levelFilter = ref('')
const readFilter = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const filteredData = computed(() => {
  let list = notifications.value
  if (typeFilter.value) list = list.filter(n => n.type === typeFilter.value)
  if (levelFilter.value) list = list.filter(n => n.level === levelFilter.value)
  if (readFilter.value !== null) list = list.filter(n => n.isRead === readFilter.value)
  return list
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const loadData = async () => {
  loading.value = true
  try { const data = await api.notification.findAll(); notifications.value = Array.isArray(data) ? data : [] } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleRead = async (row) => {
  await api.notification.markRead(row.id)
  ElMessage.success('已标记为已读')
  loadData()
}

const handleMarkAllRead = async () => {
  await api.notification.markAllRead()
  ElMessage.success('全部已读')
  loadData()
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
