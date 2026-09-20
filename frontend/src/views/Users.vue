<template>
  <div class="users">
    <el-card shadow="hover" class="users-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>👥 合作社成员管理</h3>
            <p class="header-desc">管理合作社成员信息，支持新增、编辑、删除和搜索功能</p>
          </div>
          <el-button type="primary" @click="handleAdd" class="add-btn">
            <el-icon><Plus /></el-icon>
            新增成员
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索姓名、电话、作物类型..."
          :prefix-icon="Search"
          clearable
          style="width: 320px;"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </div>

      <!-- 成员表格 -->
      <el-table :data="filteredMembers" style="width: 100%" :stripe="true" :border="true" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="姓名" min-width="120">
          <template #default="scope">
            <div class="user-info">
              <el-avatar :size="36" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                {{ scope.row.name ? scope.row.name.charAt(0) : '?' }}
              </el-avatar>
              <span class="username">{{ scope.row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" min-width="140" />
        <el-table-column prop="joinDate" label="入社日期" min-width="120">
          <template #default="scope">
            {{ formatDate(scope.row.joinDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="cropType" label="作物类型" width="120" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.cropType" type="success" size="small">{{ scope.row.cropType }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="role" label="角色" width="100" align="center">
          <template #default="scope">
            <el-tag :type="roleTagType(scope.row.role)" size="small">
              {{ roleLabel(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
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
          :total="filteredMembers.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </el-card>

    <!-- 新增/编辑成员对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入成员姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="入社日期" prop="joinDate">
          <el-date-picker
            v-model="form.joinDate"
            type="date"
            placeholder="选择入社日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="作物类型" prop="cropType">
          <el-select v-model="form.cropType" placeholder="请选择作物类型" clearable style="width: 100%;">
            <el-option label="粮食" value="粮食" />
            <el-option label="蔬菜" value="蔬菜" />
            <el-option label="水果" value="水果" />
            <el-option label="肉禽" value="肉禽" />
            <el-option label="水产" value="水产" />
          </el-select>
        </el-form-item>
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入登录账号" />
        </el-form-item>
        <el-form-item label="密码" :prop="form.id ? '' : 'password'">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%;">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="负责人" value="LEADER" />
            <el-option label="普通成员" value="MEMBER" />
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
import {
  Plus,
  Search,
  Refresh,
  Edit,
  Delete
} from '@element-plus/icons-vue'
import api from '../api'

const members = ref([])
const searchQuery = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增成员')
const formRef = ref(null)

const form = reactive({
  id: '',
  name: '',
  phone: '',
  joinDate: '',
  cropType: '',
  username: '',
  password: '',
  role: 'MEMBER'
})

const rules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入登录账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为 6 个字符', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

// 前端过滤搜索（后期可换后端搜索接口）
const filteredMembers = computed(() => {
  if (!searchQuery.value) return members.value
  const kw = searchQuery.value.toLowerCase()
  return members.value.filter(m =>
    (m.name && m.name.toLowerCase().includes(kw)) ||
    (m.phone && m.phone.includes(kw)) ||
    (m.cropType && m.cropType.toLowerCase().includes(kw))
  )
})

// 角色展示
const roleLabel = (role) => {
  const map = { ADMIN: '管理员', LEADER: '负责人', MEMBER: '普通成员' }
  return map[role] || role || '-'
}

const roleTagType = (role) => {
  const map = { ADMIN: 'danger', LEADER: 'warning', MEMBER: 'info' }
  return map[role] || 'info'
}

// 日期格式化
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  if (isNaN(d.getTime())) return dateStr
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// 加载成员列表
const loadMembers = async () => {
  loading.value = true
  try {
    const data = await api.member.findAll()
    members.value = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error('加载成员列表失败')
    console.error('加载成员列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  // filteredMembers 是 computed，自动响应
}

// 重置搜索
const resetSearch = () => {
  searchQuery.value = ''
  currentPage.value = 1
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增成员'
  Object.assign(form, {
    id: '',
    name: '',
    phone: '',
    joinDate: '',
    cropType: '',
    username: '',
    password: '',
    role: 'MEMBER'
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑成员'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    phone: row.phone,
    joinDate: row.joinDate ? formatDate(row.joinDate) : '',
    cropType: row.cropType,
    username: row.username,
    password: '',
    role: row.role
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该成员吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await api.member.delete(id)
      ElMessage.success('删除成员成功')
      loadMembers()
    } catch (error) {
      ElMessage.error('删除成员失败')
      console.error('删除成员失败:', error)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          // 编辑：密码为空则不传
          const payload = { ...form }
          if (!payload.password) delete payload.password
          await api.member.update(payload)
          ElMessage.success('更新成员成功')
        } else {
          await api.member.insert(form)
          ElMessage.success('新增成员成功')
        }
        dialogVisible.value = false
        loadMembers()
      } catch (error) {
        // 拦截器已弹错误提示
        console.error('操作失败:', error)
      }
    }
  })
}

// 组件加载时获取成员列表
onMounted(() => {
  loadMembers()
})
</script>

<style scoped>
.users {
  padding: 0;
}

.users-card {
  border: none;
}

.users-card :deep(.el-card__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left h3 {
  margin: 0 0 4px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.add-btn:hover {
  background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
}

.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.username {
  font-weight: 500;
  color: #303133;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
