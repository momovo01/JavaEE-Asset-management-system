<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>固定资产管理</span>
          <el-button type="primary" @click="handleAdd">新增固定资产</el-button>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-input
          v-model="searchForm.assetName"
          placeholder="按资产名称搜索"
          style="width: 300px"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
        
        <el-select
          v-model="searchForm.categoryId"
          placeholder="按类别筛选"
          style="width: 200px; margin-left: 10px"
          clearable
          @change="handleSearch"
        >
          <el-option label="全部类别" :value="null" />
          <el-option
            v-for="category in categoryOptions"
            :key="category.id"
            :label="category.categoryName"
            :value="category.id"
          />
        </el-select>
        
        <el-button type="info" @click="handleReset" style="margin-left: 10px">
          重置
        </el-button>
      </div>

      <!-- 表格区域 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="assetCode" label="资产编号" width="120" align="center" />
        <el-table-column prop="assetName" label="资产名称" min-width="150" />
        <el-table-column prop="categoryName" label="类别名称" width="120" align="center" />
        <el-table-column prop="brand" label="品牌" width="100" align="center" />
        <el-table-column prop="model" label="型号" width="120" align="center" />
        <el-table-column prop="specification" label="规格" width="120" align="center" />
        <el-table-column prop="serialNumber" label="序列号" width="120" align="center" />
        <el-table-column prop="purchaseDate" label="购买日期" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.purchaseDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="purchasePrice" label="购买价格" width="100" align="center">
          <template #default="{ row }">
            {{ formatCurrency(row.purchasePrice) }}
          </template>
        </el-table-column>
        <el-table-column prop="currentValue" label="当前价值" width="100" align="center">
          <template #default="{ row }">
            {{ formatCurrency(row.currentValue) }}
          </template>
        </el-table-column>
        <el-table-column prop="supplier" label="供应商" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="存放位置" width="120" align="center" />
        <el-table-column prop="department" label="使用部门" width="120" align="center" />
        <el-table-column prop="warrantyPeriod" label="保修期(月)" width="100" align="center" />
        <el-table-column prop="warrantyEndDate" label="保修到期日" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.warrantyEndDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="depreciationMethod" label="折旧方法" width="100" align="center" />
        <el-table-column prop="depreciationRate" label="折旧率" width="80" align="center" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        label-position="right"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="资产编号" prop="assetCode">
              <el-input v-model="formData.assetCode" placeholder="请输入资产编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资产名称" prop="assetName">
              <el-input v-model="formData.assetName" placeholder="请输入资产名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资产类别" prop="categoryId">
              <el-select v-model="formData.categoryId" placeholder="请选择资产类别" style="width: 100%">
                <el-option
                  v-for="category in categoryOptions"
                  :key="category.id"
                  :label="category.categoryName"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="formData.brand" placeholder="请输入品牌" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="formData.model" placeholder="请输入型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="specification">
              <el-input v-model="formData.specification" placeholder="请输入规格" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="序列号" prop="serialNumber">
              <el-input v-model="formData.serialNumber" placeholder="请输入序列号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购买日期" prop="purchaseDate">
              <el-date-picker
                v-model="formData.purchaseDate"
                type="date"
                placeholder="选择购买日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购买价格" prop="purchasePrice">
              <el-input-number
                v-model="formData.purchasePrice"
                :min="0"
                :precision="2"
                placeholder="请输入购买价格"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="当前价值" prop="currentValue">
              <el-input-number
                v-model="formData.currentValue"
                :min="0"
                :precision="2"
                placeholder="请输入当前价值"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplier">
              <el-input v-model="formData.supplier" placeholder="请输入供应商" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="空闲" value="空闲" />
                <el-option label="使用中" value="使用中" />
                <el-option label="维修中" value="维修中" />
                <el-option label="借用中" value="借用中" />
                <el-option label="报废" value="报废" />
                <el-option label="丢失" value="丢失" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="存放位置" prop="location">
              <el-input v-model="formData.location" placeholder="请输入存放位置" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用人ID" prop="userId">
              <el-input-number v-model="formData.userId" :min="0" placeholder="请输入使用人ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用部门" prop="department">
              <el-input v-model="formData.department" placeholder="请输入使用部门" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保修期(月)" prop="warrantyPeriod">
              <el-input-number v-model="formData.warrantyPeriod" :min="0" placeholder="请输入保修期" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保修到期日" prop="warrantyEndDate">
              <el-date-picker
                v-model="formData.warrantyEndDate"
                type="date"
                placeholder="选择保修到期日"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="折旧方法" prop="depreciationMethod">
              <el-input v-model="formData.depreciationMethod" placeholder="请输入折旧方法" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="折旧率" prop="depreciationRate">
              <el-input-number
                v-model="formData.depreciationRate"
                :min="0"
                :max="1"
                :step="0.01"
                :precision="4"
                placeholder="请输入折旧率"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="formData.remark"
                type="textarea"
                :rows="3"
                placeholder="请输入备注信息"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import axios from 'axios'

// API基础URL
const API_BASE = '/api/admin/fixed-asset'
const CATEGORY_API_BASE = '/api/admin/asset-category'

// 响应式数据
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const tableData = ref([])
const categoryOptions = ref([])

// 搜索表单
const searchForm = reactive({
  assetName: '',
  categoryId: null
})

// 分页配置
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表单数据
const formData = reactive({
  id: null,
  assetCode: '',
  assetName: '',
  categoryId: null,
  brand: '',
  model: '',
  specification: '',
  serialNumber: '',
  purchaseDate: null,
  purchasePrice: null,
  currentValue: null,
  supplier: '',
  status: '空闲',
  location: '',
  userId: null,
  department: '',
  warrantyPeriod: null,
  warrantyEndDate: null,
  depreciationMethod: '',
  depreciationRate: null,
  remark: ''
})

// 表单验证规则
const formRules = {
  assetCode: [{ required: true, message: '请输入资产编号', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入资产名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择资产类别', trigger: 'change' }],
  purchaseDate: [{ required: true, message: '请选择购买日期', trigger: 'change' }],
  purchasePrice: [{ required: true, message: '请输入购买价格', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  location: [{ required: true, message: '请输入存放位置', trigger: 'blur' }],
  department: [{ required: true, message: '请输入使用部门', trigger: 'blur' }]
}

// 计算属性
const dialogTitle = computed(() => formData.id ? '编辑固定资产' : '新增固定资产')

// 状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    '空闲': 'success',
    '使用中': 'primary',
    '维修中': 'warning',
    '借用中': 'info',
    '报废': 'danger',
    '丢失': 'danger'
  }
  return typeMap[status] || 'info'
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

// 格式化货币
const formatCurrency = (amount) => {
  if (!amount) return '-'
  return '¥' + Number(amount).toLocaleString()
}

// 获取资产类别列表
const fetchCategories = async () => {
  try {
    const response = await axios.get(`${CATEGORY_API_BASE}/list`)
    categoryOptions.value = response.data.data || []
  } catch (error) {
    console.error('获取资产类别列表失败:', error)
    ElMessage.error('获取资产类别失败')
  }
}

// 获取固定资产列表
const fetchFixedAssets = async () => {
  loading.value = true
  try {
    const response = await axios.get(`${API_BASE}/list`)
    let data = response.data.data || []
    
    // 处理类别名称显示
    data = data.map(item => {
      const category = categoryOptions.value.find(cat => cat.id === item.categoryId)
      return {
        ...item,
        categoryName: category ? category.categoryName : '未知类别'
      }
    })
    
    // 应用搜索过滤
    if (searchForm.assetName) {
      data = data.filter(item => 
        item.assetName && item.assetName.includes(searchForm.assetName)
      )
    }
    
    // 应用类别筛选
    if (searchForm.categoryId) {
      data = data.filter(item => item.categoryId === searchForm.categoryId)
    }
    
    // 应用分页
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = data.slice(start, end)
    pagination.total = data.length
  } catch (error) {
    console.error('获取固定资产列表失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  fetchFixedAssets()
}

// 重置搜索条件
const handleReset = () => {
  searchForm.assetName = ''
  searchForm.categoryId = null
  pagination.current = 1
  fetchFixedAssets()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchFixedAssets()
}

// 当前页改变
const handleCurrentChange = (current) => {
  pagination.current = current
  fetchFixedAssets()
}

// 新增固定资产
const handleAdd = () => {
  Object.keys(formData).forEach(key => {
    if (key === 'status') {
      formData[key] = '空闲'
    } else {
      formData[key] = null
    }
  })
  dialogVisible.value = true
}

// 编辑固定资产
const handleEdit = (row) => {
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除固定资产
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条固定资产记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`${API_BASE}/${id}`)
    ElMessage.success('删除成功')
    fetchFixedAssets()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (formData.id) {
      // 编辑
      await axios.put(API_BASE, formData)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await axios.post(API_BASE, formData)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    fetchFixedAssets()
  } catch (error) {
    if (error.response) {
      ElMessage.error(error.response.data.message || '操作失败')
    } else if (error !== 'cancel') {
      console.error('提交失败:', error)
    }
  } finally {
    submitting.value = false
  }
}

// 初始化
onMounted(async () => {
  await fetchCategories()
  await fetchFixedAssets()
})
</script>

<style scoped>
.page-container {
  width: 100%;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-area {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-table .cell) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>