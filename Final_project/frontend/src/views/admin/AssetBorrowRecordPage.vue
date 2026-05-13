<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资产领用记录</span>
          <el-button type="primary" @click="handleAdd">新增领用记录</el-button>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchForm.keyword"
              placeholder="按领用单号、资产编号或资产名称搜索"
              style="width: 100%"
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
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.assetType"
              placeholder="按资产类型筛选"
              style="width: 100%"
              clearable
              @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option label="固定资产" value="FIXED" />
              <el-option label="车辆资产" value="VEHICLE" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select
v-model="searchForm.status"
              placeholder="按状态筛选"
              style="width: 100%"
              clearable
              @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option label="审批中" value="审批中" />
              <el-option label="已批准" value="已批准" />
              <el-option label="已拒绝" value="已拒绝" />
              <el-option label="使用中" value="使用中" />
              <el-option label="已归还" value="已归还" />
              <el-option label="超期未还" value="超期未还" />
            </el-select>
          </el-col>
        </el-row>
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
        <el-table-column prop="recordNo" label="领用单号" width="150" align="center" />
        <el-table-column prop="assetCode" label="资产编号" width="120" align="center" show-overflow-tooltip />
        <el-table-column prop="assetName" label="资产名称" width="150" align="center" show-overflow-tooltip />
        <el-table-column prop="assetType" label="资产类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.assetType === 'FIXED' ? 'primary' : 'success'">
              {{ row.assetType === 'FIXED' ? '固定资产' : '车辆资产' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="employeeId" label="工号" width="100" align="center" show-overflow-tooltip />
        <el-table-column prop="borrowUserName" label="姓名" width="100" align="center" show-overflow-tooltip />
        
        <el-table-column prop="borrowDepartment" label="领用部门" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="borrowDate" label="领用日期" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.borrowDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="expectedReturnDate" label="预计归还" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.expectedReturnDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualReturnDate" label="实际归还" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.actualReturnDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="领用用途" min-width="200" show-overflow-tooltip />
        
        <el-table-column prop="approverId" label="审批人ID" width="100" align="center" />
        <el-table-column prop="approvalOpinion" label="审批意见" min-width="150" show-overflow-tooltip />
        <el-table-column prop="approvalTime" label="审批时间" width="150" align="center">
          <template #default="{ row }">
            {{ formatDateTime(row.approvalTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" size="small" @click="handleApprove(row)" v-if="row.status === '审批中'">审批</el-button>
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
            <el-form-item label="领用单号" prop="recordNo">
              <el-input v-model="formData.recordNo" placeholder="请输入领用单号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资产ID" prop="assetId">
              <el-input-number v-model="formData.assetId" :min="1" placeholder="请输入资产ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资产类型" prop="assetType">
              <el-select v-model="formData.assetType" placeholder="请选择资产类型" style="width: 100%">
                <el-option label="固定资产" value="FIXED" />
                <el-option label="车辆资产" value="VEHICLE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="领用人ID" prop="borrowUserId">
              <el-input-number v-model="formData.borrowUserId" :min="1" placeholder="请输入领用人ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="领用部门" prop="borrowDepartment">
              <el-input v-model="formData.borrowDepartment" placeholder="请输入领用部门" />
            </el-form-item>
          </el-col>
<el-col :span="12">
            <el-form-item label="领用日期" prop="borrowDate">
              <el-date-picker
                v-model="formData.borrowDate"
                type="date"
                placeholder="选择领用日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计归还日期" prop="expectedReturnDate">
              <el-date-picker
                v-model="formData.expectedReturnDate"
                type="date"
                placeholder="选择预计归还日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际归还日期" prop="actualReturnDate">
              <el-date-picker
                v-model="formData.actualReturnDate"
                type="date"
                placeholder="选择实际归还日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="领用用途" prop="purpose">
              <el-input
                v-model="formData.purpose"
                type="textarea"
                :rows="3"
                placeholder="请输入领用用途"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="审批中" value="审批中" />
                <el-option label="已批准" value="已批准" />
<el-option label="已拒绝" value="已拒绝" />
                <el-option label="使用中" value="使用中" />
                <el-option label="已归还" value="已归还" />
                <el-option label="超期未还" value="超期未还" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批人ID" prop="approverId">
              <el-input-number v-model="formData.approverId" :min="1" placeholder="请输入审批人ID" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="审批意见" prop="approvalOpinion">
              <el-input
                v-model="formData.approvalOpinion"
                type="textarea"
                :rows="3"
                placeholder="请输入审批意见"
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

    <!-- 审批对话框 -->
    <el-dialog
      v-model="approveDialogVisible"
      title="审批领用记录"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="approveFormRef"
        :model="approveFormData"
        :rules="approveFormRules"
        label-width="100px"
label-position="right"
      >
        <el-form-item label="审批结果" prop="status">
          <el-radio-group v-model="approveFormData.status">
            <el-radio label="已批准">批准</el-radio>
            <el-radio label="已拒绝">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见" prop="approvalOpinion">
          <el-input
            v-model="approveFormData.approvalOpinion"
            type="textarea"
            :rows="4"
            placeholder="请输入审批意见"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="approveDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleApproveSubmit" :loading="approving">确定</el-button>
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
const API_BASE = '/api/admin/asset-borrow'
const FIXED_ASSET_API = '/api/admin/fixed-asset'
const VEHICLE_ASSET_API = '/api/admin/vehicle-asset'
const USER_API = '/api/admin/user'

// 响应式数据
const loading = ref(false)
const dialogVisible = ref(false)
const approveDialogVisible = ref(false)
const submitting = ref(false)
const approving = ref(false)
const formRef = ref()
const approveFormRef = ref()
const tableData = ref([])
const currentApproveRecord = ref(null)
const fixedAssetOptions = ref([])
const vehicleAssetOptions = ref([])
const userOptions = ref([])

// 搜索表单
const searchForm = reactive({
  keyword: '',
  assetType: '',
  status: ''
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
  recordNo: '',
  assetId: null,
  assetType: 'FIXED',
  borrowUserId: null,
  borrowDepartment: '',
  borrowDate: null,
  expectedReturnDate: null,
  actualReturnDate: null,
  purpose: '',
  status: '审批中',
  approverId: null,
  approvalOpinion: '',
  approvalTime: null,
  remark: ''
})

// 审批表单数据
const approveFormData = reactive({
  status: '已批准',
  approvalOpinion: ''
})

// 表单验证规则
const formRules = {
  recordNo: [{ required: true, message: '请输入领用单号', trigger: 'blur' }],
  assetId: [{ required: true, message: '请输入资产ID', trigger: 'blur' }],
  assetType: [{ required: true, message: '请选择资产类型', trigger: 'change' }],
  borrowUserId: [{ required: true, message: '请输入领用人ID', trigger: 'blur' }],
  borrowDepartment: [{ required: true, message: '请输入领用部门', trigger: 'blur' }],
  borrowDate: [{ required: true, message: '请选择领用日期', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入领用用途', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 审批表单验证规则
const approveFormRules = {
  status: [{ required: true, message: '请选择审批结果', trigger: 'change' }],
  approvalOpinion: [{ required: true, message: '请输入审批意见', trigger: 'blur' }]
}

// 计算属性
const dialogTitle = computed(() => formData.id ? '编辑领用记录' : '新增领用记录')

// 状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    '审批中': 'warning',
    '已批准': 'success',
    '已拒绝': 'danger',
    '使用中': 'primary',
    '已归还': 'info',
    '超期未还': 'danger'
  }
  return typeMap[status] || 'info'
}

// 资产类型标签
const getAssetTypeTag = (assetType) => {
  const typeMap = {
    'FIXED': 'primary',
    'VEHICLE': 'success'
  }
  return typeMap[assetType] || 'info'
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString()
}

// 获取资产领用记录列表
const fetchAssetBorrowRecords = async () => {
  loading.value = true
  try {
    // 确保资产列表和用户列表已加载
    await Promise.all([fetchAssets(), fetchUsers()])
    
    const response = await axios.get(`${API_BASE}/list`)
    let data = response.data.data || []
    
    // 应用搜索过滤
    if (searchForm.keyword) {
      data = data.filter(item => {
        const keyword = searchForm.keyword.toLowerCase()
        const assetName = getAssetName(item).toLowerCase()
        const assetCode = getAssetCode(item).toLowerCase()
        return (
          (item.recordNo && item.recordNo.toLowerCase().includes(keyword)) ||
          (assetName && assetName.includes(keyword)) ||
          (assetCode && assetCode.includes(keyword))
        )
      })
    }
    
    // 按资产类型筛选
    if (searchForm.assetType) {
      data = data.filter(item => item.assetType === searchForm.assetType)
    }
    
    // 按状态筛选
    if (searchForm.status) {
      data = data.filter(item => item.status === searchForm.status)
    }
    
    // 处理数据，添加资产编号、资产名称和用户工号
    data = data.map(item => ({
      ...item,
      assetCode: getAssetCode(item),
      assetName: getAssetName(item),
      employeeId: getEmployeeId(item.borrowUserId),
      borrowUserName: getUserName(item.borrowUserId)
    }))
    
    // 应用分页
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = data.slice(start, end)
    pagination.total = data.length
  } catch (error) {
    console.error('获取资产领用记录列表失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 获取资产编号
const getAssetCode = (record) => {
  if (!record.assetId || !record.assetType) return '-'
  
  if (record.assetType === 'FIXED') {
    const fixedAsset = fixedAssetOptions.value.find(asset => asset.id === record.assetId)
    return fixedAsset ? fixedAsset.assetCode : `资产ID: ${record.assetId}`
  } else if (record.assetType === 'VEHICLE') {
    const vehicleAsset = vehicleAssetOptions.value.find(asset => asset.id === record.assetId)
    return vehicleAsset ? vehicleAsset.assetCode : `车辆ID: ${record.assetId}`
  }
  return '-'
}

// 获取资产名称（固定资产显示资产名称，车辆资产显示品牌+型号）
const getAssetName = (record) => {
  if (!record.assetId || !record.assetType) return '-'
  
  if (record.assetType === 'FIXED') {
    const fixedAsset = fixedAssetOptions.value.find(asset => asset.id === record.assetId)
    return fixedAsset ? fixedAsset.assetName : `资产ID: ${record.assetId}`
  } else if (record.assetType === 'VEHICLE') {
    const vehicleAsset = vehicleAssetOptions.value.find(asset => asset.id === record.assetId)
    return vehicleAsset ? `${vehicleAsset.brand} ${vehicleAsset.model}` : `车辆ID: ${record.assetId}`
  }
  return '-'
}

// 获取用户工号
const getEmployeeId = (userId) => {
  if (!userId) return '-'
  const user = userOptions.value.find(user => user.id === userId)
  return user ? user.employeeId : `用户ID: ${userId}`
}

// 获取用户姓名
const getUserName = (userId) => {
  if (!userId) return '-'
  const user = userOptions.value.find(user => user.id === userId)
  return user ? user.realName : `用户ID: ${userId}`
}

// 获取资产列表
const fetchAssets = async () => {
  try {
    // 如果已经加载过，直接返回
    if (fixedAssetOptions.value.length > 0 && vehicleAssetOptions.value.length > 0) {
      return
    }
    
    const [fixedResponse, vehicleResponse] = await Promise.all([
      axios.get(`${FIXED_ASSET_API}/list`),
      axios.get(`${VEHICLE_ASSET_API}/list`)
    ])
    fixedAssetOptions.value = fixedResponse.data.data || []
    vehicleAssetOptions.value = vehicleResponse.data.data || []
  } catch (error) {
    console.error('获取资产列表失败:', error)
    // 即使获取失败，也设置空数组避免后续错误
    fixedAssetOptions.value = []
    vehicleAssetOptions.value = []
  }
}

// 获取用户列表
const fetchUsers = async () => {
  try {
    // 如果已经加载过，直接返回
    if (userOptions.value.length > 0) {
      return
    }
    
    const response = await axios.get(`${USER_API}/list`)
    userOptions.value = response.data.data || []
  } catch (error) {
    console.error('获取用户列表失败:', error)
    // 即使获取失败，也设置空数组避免后续错误
    userOptions.value = []
  }
}

// 初始化
onMounted(async () => {
  // 先加载资产和用户数据，再加载领用记录
  await Promise.all([fetchAssets(), fetchUsers()])
  await fetchAssetBorrowRecords()
})

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  fetchAssetBorrowRecords()
}

// 重置搜索
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.assetType = ''
  searchForm.status = ''
  pagination.current = 1
  fetchAssetBorrowRecords()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchAssetBorrowRecords()
}

// 当前页改变
const handleCurrentChange = (current) => {
  pagination.current = current
  fetchAssetBorrowRecords()
}

// 新增领用记录
const handleAdd = () => {
  Object.keys(formData).forEach(key => {
    if (key === 'status') {
      formData[key] = '审批中'
    } else if (key === 'assetType') {
      formData[key] = 'FIXED'
    } else {
      formData[key] = null
    }
  })
  dialogVisible.value = true
}

// 编辑领用记录
const handleEdit = (row) => {
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 审批领用记录
const handleApprove = (row) => {
  currentApproveRecord.value = row
  approveFormData.status = '已批准'
  approveFormData.approvalOpinion = ''
  approveDialogVisible.value = true
}

// 删除领用记录
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条领用记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`${API_BASE}/${id}`)
    ElMessage.success('删除成功')
    fetchAssetBorrowRecords()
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
    fetchAssetBorrowRecords()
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

// 提交审批
const handleApproveSubmit = async () => {
  if (!approveFormRef.value) return
  
  try {
    await approveFormRef.value.validate()
    approving.value = true
    
    const approveData = {
      ...currentApproveRecord.value,
      status: approveFormData.status,
      approvalOpinion: approveFormData.approvalOpinion,
      approvalTime: new Date().toISOString(),
      approverId: 1 // 这里应该使用当前登录用户的ID
    }
    
    await axios.put(API_BASE, approveData)
    ElMessage.success('审批成功')
    approveDialogVisible.value = false
    fetchAssetBorrowRecords()
  } catch (error) {
    if (error.response) {
      ElMessage.error(error.response.data.message || '审批失败')
    } else if (error !== 'cancel') {
      console.error('审批失败:', error)
    }
  } finally {
    approving.value = false
  }
}

// 初始化
onMounted(async () => {
  await Promise.all([
    fetchAssets(),
    fetchUsers(),
    fetchAssetBorrowRecords()
  ])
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