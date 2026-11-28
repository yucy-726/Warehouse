<template>
  <div class="suppliers">
    <el-card shadow="hover" class="suppliers-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>🏢 客户管理</h3>
            <p class="header-desc">管理合作社的销售客户，包括批发商、商超、食堂、电商等</p>
          </div>
          <el-button type="primary" @click="handleAdd" class="add-btn">
            <el-icon><Plus /></el-icon>
            新增客户
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索客户名称、联系人、电话..."
          :prefix-icon="Search"
          clearable
          style="width: 300px;"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="typeFilter" placeholder="客户类型" clearable style="width: 130px;">
          <el-option label="批发商" value="批发商" />
          <el-option label="商超" value="商超" />
          <el-option label="食堂" value="食堂" />
          <el-option label="电商" value="电商" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </div>

      <!-- 客户表格 -->
      <el-table :data="pagedCustomers" style="width: 100%" :stripe="true" :border="true" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="客户名称" min-width="160">
          <template #default="scope">
            <div class="supplier-info">
              <el-avatar :size="32" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                {{ scope.row.name ? scope.row.name.charAt(0) : '?' }}
              </el-avatar>
              <span class="supplier-name">{{ scope.row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag type="warning" size="small">{{ scope.row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contact" label="联系人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="creditLevel" label="信用等级" width="100" align="center">
          <template #default="scope">
            <el-tag :type="creditTagType(scope.row.creditLevel)" size="small">{{ scope.row.creditLevel || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" text @click="handleEdit(scope.row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button size="small" type="danger" text @click="handleDelete(scope.row.id)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredCustomers.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </el-card>

    <!-- 新增/编辑客户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="客户名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="客户类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%;">
            <el-option label="批发商" value="批发商" />
            <el-option label="商超" value="商超" />
            <el-option label="食堂" value="食堂" />
            <el-option label="电商" value="电商" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人" prop="contact">
          <el-input v-model="form.contact" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" :rows="2" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="信用等级" prop="creditLevel">
          <el-select v-model="form.creditLevel" placeholder="请选择信用等级" style="width: 100%;">
            <el-option label="A级" value="A" />
            <el-option label="B级" value="B" />
            <el-option label="C级" value="C" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete } from '@element-plus/icons-vue'
import api from '../api'

const customers = ref([])
const searchQuery = ref('')
const typeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增客户')
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  type: '',
  contact: '',
  phone: '',
  address: '',
  creditLevel: 'B'
})

const rules = {
  name: [{ required: true, message: '请输入客户名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择客户类型', trigger: 'change' }]
}

const creditTagType = (level) => {
  const map = { 'A': 'success', 'B': 'warning', 'C': 'danger' }
  return map[level] || 'info'
}

const filteredCustomers = computed(() => {
  let list = customers.value
  if (searchQuery.value) {
    const kw = searchQuery.value.toLowerCase()
    list = list.filter(c =>
      (c.name && c.name.toLowerCase().includes(kw)) ||
      (c.contact && c.contact.toLowerCase().includes(kw)) ||
      (c.phone && c.phone.includes(kw))
    )
  }
  if (typeFilter.value) list = list.filter(c => c.type === typeFilter.value)
  return list
})

// 客户端分页
const pagedCustomers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredCustomers.value.slice(start, start + pageSize.value)
})

const loadCustomers = async () => {
  loading.value = true
  try {
    const data = await api.customer.findAll()
    customers.value = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error('加载客户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { currentPage.value = 1 }
const resetSearch = () => { searchQuery.value = ''; typeFilter.value = ''; currentPage.value = 1 }

const handleAdd = () => {
  dialogTitle.value = '新增客户'
  Object.assign(form, { id: null, name: '', type: '', contact: '', phone: '', address: '', creditLevel: 'B' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑客户'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    type: row.type,
    contact: row.contact,
    phone: row.phone,
    address: row.address,
    creditLevel: row.creditLevel
  })
  dialogVisible.value = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该客户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await api.customer.delete(id)
      ElMessage.success('删除成功')
      loadCustomers()
    } catch (error) {
      // 拦截器已弹错误
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    if (form.id) {
      await api.customer.update(form)
      ElMessage.success('更新客户成功')
    } else {
      await api.customer.insert(form)
      ElMessage.success('新增客户成功')
    }
    dialogVisible.value = false
    loadCustomers()
  } catch (error) {
    // validate 失败或 API 错误
  }
}

onMounted(() => { loadCustomers() })
</script>

<style scoped>
.suppliers { padding: 0; }
.suppliers-card { border: none; }
.suppliers-card :deep(.el-card__header) { padding: 20px 24px; border-bottom: 1px solid #f0f0f0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left h3 { margin: 0 0 4px 0; font-size: 18px; font-weight: 600; color: #303133; }
.header-desc { margin: 0; font-size: 13px; color: #909399; }
.add-btn { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; }
.add-btn:hover { background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%); }
.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 20px; padding: 16px; background: #f5f7fa; border-radius: 8px; }
.supplier-info { display: flex; align-items: center; gap: 10px; }
.supplier-name { font-weight: 500; color: #303133; }
.pagination { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f0f0f0; }
.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; }
</style>
