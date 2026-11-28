<template>
  <div class="products">
    <el-card shadow="hover" class="products-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>🥬 农产品管理</h3>
            <p class="header-desc">管理合作社农产品信息，支持认证标识、品类筛选和保质期管理</p>
          </div>
          <el-button type="primary" @click="handleAdd" class="add-btn">
            <el-icon><Plus /></el-icon>
            新增农产品
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索农产品名称、产地..."
          :prefix-icon="Search"
          clearable
          style="width: 280px;"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="categoryFilter" placeholder="品类" clearable style="width: 140px;">
          <el-option label="粮食" value="粮食" />
          <el-option label="蔬菜" value="蔬菜" />
          <el-option label="水果" value="水果" />
          <el-option label="肉禽" value="肉禽" />
          <el-option label="水产" value="水产" />
        </el-select>
        <el-select v-model="certFilter" placeholder="认证" clearable style="width: 140px;">
          <el-option label="有机" value="有机" />
          <el-option label="绿色" value="绿色" />
          <el-option label="无公害" value="无公害" />
          <el-option label="普通" value="普通" />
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

      <!-- 农产品表格 -->
      <el-table :data="pagedProducts" style="width: 100%" :stripe="true" :border="true" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="农产品名称" min-width="160">
          <template #default="scope">
            <div class="product-info">
              <span class="product-name">{{ scope.row.name }}</span>
              <el-tag v-if="scope.row.certification" :type="certTagType(scope.row.certification)" size="small" effect="dark" style="margin-left: 8px;">
                {{ scope.row.certification }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="品类" width="100" align="center">
          <template #default="scope">
            <el-tag type="success" size="small">{{ scope.row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="origin" label="产地" min-width="120" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="certification" label="认证" width="100" align="center">
          <template #default="scope">
            <span v-if="scope.row.certification">{{ scope.row.certification }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="shelfLifeDays" label="保质期(天)" width="110" align="center">
          <template #default="scope">
            <span v-if="scope.row.shelfLifeDays">{{ scope.row.shelfLifeDays }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="安全库存" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.minStock" type="warning" size="small">{{ scope.row.minStock }} kg</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="参考价" width="100" align="right">
          <template #default="scope">
            <span v-if="scope.row.price" class="price-text">¥{{ scope.row.price }}</span>
            <span v-else>-</span>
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
          :total="filteredProducts.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </el-card>

    <!-- 新增/编辑农产品对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="110px" :rules="rules" ref="formRef">
        <el-form-item label="农产品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入农产品名称" />
        </el-form-item>
        <el-form-item label="品类" prop="category">
          <el-select v-model="form.category" placeholder="请选择品类" style="width: 100%;">
            <el-option label="粮食" value="粮食" />
            <el-option label="蔬菜" value="蔬菜" />
            <el-option label="水果" value="水果" />
            <el-option label="肉禽" value="肉禽" />
            <el-option label="水产" value="水产" />
          </el-select>
        </el-form-item>
        <el-form-item label="产地" prop="origin">
          <el-input v-model="form.origin" placeholder="请输入产地，如：山东寿光" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-select v-model="form.unit" placeholder="请选择单位" style="width: 100%;">
            <el-option label="斤" value="斤" />
            <el-option label="公斤" value="公斤" />
            <el-option label="吨" value="吨" />
            <el-option label="箱" value="箱" />
          </el-select>
        </el-form-item>
        <el-form-item label="认证标识" prop="certification">
          <el-select v-model="form.certification" placeholder="请选择认证" clearable style="width: 100%;">
            <el-option label="有机" value="有机" />
            <el-option label="绿色" value="绿色" />
            <el-option label="无公害" value="无公害" />
            <el-option label="普通" value="普通" />
          </el-select>
        </el-form-item>
        <el-form-item label="保质期(天)" prop="shelfLifeDays">
          <el-input v-model.number="form.shelfLifeDays" type="number" placeholder="请输入保质期天数" />
        </el-form-item>
        <el-form-item label="安全库存(kg)" prop="minStock">
          <el-input-number v-model="form.minStock" :min="0" :precision="2" placeholder="低于此值触发预警" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="参考价(元)" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="参考单价" style="width: 100%;" />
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

const products = ref([])
const searchQuery = ref('')
const categoryFilter = ref('')
const certFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增农产品')
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  category: '',
  origin: '',
  unit: '公斤',
  certification: '',
  shelfLifeDays: '',
  minStock: 50,
  price: null
})

const rules = {
  name: [
    { required: true, message: '请输入农产品名称', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择品类', trigger: 'change' }
  ],
  unit: [
    { required: true, message: '请选择单位', trigger: 'change' }
  ]
}

const certTagType = (cert) => {
  const map = { '有机': 'danger', '绿色': 'success', '无公害': 'warning', '普通': 'info' }
  return map[cert] || 'info'
}

const filteredProducts = computed(() => {
  let list = products.value
  if (searchQuery.value) {
    const kw = searchQuery.value.toLowerCase()
    list = list.filter(p =>
      (p.name && p.name.toLowerCase().includes(kw)) ||
      (p.origin && p.origin.toLowerCase().includes(kw))
    )
  }
  if (categoryFilter.value) {
    list = list.filter(p => p.category === categoryFilter.value)
  }
  if (certFilter.value) {
    list = list.filter(p => p.certification === certFilter.value)
  }
  return list
})

// 客户端分页
const pagedProducts = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredProducts.value.slice(start, start + pageSize.value)
})

const loadProducts = async () => {
  loading.value = true
  try {
    const data = await api.product.findAll()
    products.value = Array.isArray(data) ? data : []
  } catch (error) {
    ElMessage.error('加载农产品列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { currentPage.value = 1 }
const resetSearch = () => {
  searchQuery.value = ''
  categoryFilter.value = ''
  certFilter.value = ''
  currentPage.value = 1
}

const handleAdd = () => {
  dialogTitle.value = '新增农产品'
  Object.assign(form, { id: null, name: '', category: '', origin: '', unit: '公斤', certification: '', shelfLifeDays: '', minStock: 50, price: null })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑农产品'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该农产品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await api.product.delete(id)
      ElMessage.success('删除成功')
      loadProducts()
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
      await api.product.update(form)
      ElMessage.success('更新农产品成功')
    } else {
      await api.product.insert(form)
      ElMessage.success('新增农产品成功')
    }
    dialogVisible.value = false
    loadProducts()
  } catch (error) {
    // validate 失败或 API 错误
  }
}

onMounted(() => { loadProducts() })
</script>

<style scoped>
.price-text { color: #e6a23c; font-weight: 600; }
.products { padding: 0; }
.products-card { border: none; }
.products-card :deep(.el-card__header) { padding: 20px 24px; border-bottom: 1px solid #f0f0f0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left h3 { margin: 0 0 4px 0; font-size: 18px; font-weight: 600; color: #303133; }
.header-desc { margin: 0; font-size: 13px; color: #909399; }
.add-btn { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; }
.add-btn:hover { background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%); }
.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 20px; padding: 16px; background: #f5f7fa; border-radius: 8px; flex-wrap: wrap; }
.product-info { display: flex; align-items: center; }
.product-name { font-weight: 500; color: #303133; }
.pagination { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f0f0f0; }
.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; }
</style>
