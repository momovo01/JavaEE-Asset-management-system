<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维修记录管理</span>
          <el-button type="primary" @click="handleAdd">新增维修记录</el-button>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchForm.keyword"
              placeholder="按维修单号、资产编号或资产名称搜索"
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
            <el-select v-model="searchForm.assetType" placeholder="资产类型" clearable @change="handleSearch" style="width: 100%">
              <el-option label="固定资产" value="FIXED" />
              <el-option label="车辆资产" value="VEHICLE" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.status" placeholder="状态" clearable @change="handleSearch" style="width: 100%">
              <el-option label="待处理" value="待处理" />
              <el-option label="处理中" value="处理中" />
              <el-option label="已完成" value="已完成" />
              <el-option label="已取消" value="已取消" />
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
        <el-table-column prop="recordNo" label="维修单号" width="150" align="center" />
        <el-table-column prop="assetCode" label="资产编号" width="120" align="center" show-overflow-tooltip />
        <el-table-column prop="assetName" label="资产名称" width="150" align="center" show-overflow-tooltip />
        <el-table-column prop="assetType" label="资产类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getAssetTypeTag(row.assetType)">
              {{ row.assetType === 'FIXED' ? '固定资产' : '车辆资产' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reportDepartment" label="报修部门" width="120" align="center" />
        <el-table-column prop="employeeId" label="工号" width="100" align="center" show-overflow-tooltip />
        <el-table-column prop="reportUserName" label="姓名" width="100" align="center" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reportDate" label="报修日期" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.reportDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="problemDesc" label="问题描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="maintenanceType" label="维修类型" width="120" align="center" />
        <el-table-column prop="maintenanceVendor" label="维修厂商" width="150" align="center" />
        
        
        <el-table-column prop="resultDesc" label="维修结果" min-width="200" show-overflow-tooltip />
        <el-table-column prop="qualityAssurance" label="质保信息" width="120" align="center" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" size="small" @click="handleProcess(row)" v-if="row.status === '待处理' || row.status === '处理中'">处理</el-button>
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
            <el-form-item label="维修单号" prop="recordNo">
              <el-input v-model="formData.recordNo" placeholder="请输入维修单号" />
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
            <el-form-item label="报修人ID" prop="reportUserId">
              <el-input-number v-model="formData.reportUserId" :min="1" placeholder="请输入报修人ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报修部门" prop="reportDepartment">
              <el-input v-model="formData.reportDepartment" placeholder="请输入报修部门" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报修日期" prop="reportDate">
              <el-date-picker
                v-model="formData.reportDate"
                type="date"
                placeholder="选择报修日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="问题描述" prop="problemDesc">
              <el-input
                v-model="formData.problemDesc"
                type="textarea"
                :rows="3"
                placeholder="请输入问题描述"
              />
</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修类型" prop="maintenanceType">
              <el-input v-model="formData.maintenanceType" placeholder="请输入维修类型" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修厂商" prop="maintenanceVendor">
              <el-input v-model="formData.maintenanceVendor" placeholder="请输入维修厂商" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修费用" prop="cost">
              <el-input-number
                v-model="formData.cost"
                :min="0"
                :precision="2"
                placeholder="请输入维修费用"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修开始日期" prop="startDate">
              <el-date-picker
                v-model="formData.startDate"
                type="date"
                placeholder="选择维修开始日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修结束日期" prop="endDate">
              <el-date-picker
                v-model="formData.endDate"
                type="date"
                placeholder="选择维修结束日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="待处理" value="待处理" />
                <el-option label="处理中" value="处理中" />
                <el-option label="已完成" value="已完成" />
                <el-option label="已取消" value="已取消" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="维修结果描述" prop="resultDesc">
              <el-input
                v-model="formData.resultDesc"
                type="textarea"
                :rows="3"
                placeholder="请输入维修结果描述"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="质保信息" prop="qualityAssurance">
              <el-input v-model="formData.qualityAssurance" placeholder="请输入质保信息" />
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

    <!-- 处理对话框 -->
    <el-dialog
      v-model="processDialogVisible"
      title="处理维修记录"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="processFormRef"
        :model="processFormData"
        :rules="processFormRules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="处理结果" prop="status">
          <el-radio-group v-model="processFormData.status">
            <el-radio label="处理中">处理中</el-radio>
            <el-radio label="已完成">已完成</el-radio>
            <el-radio label="已取消">已取消</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="维修结果描述" prop="resultDesc">
          <el-input
            v-model="processFormData.resultDesc"
            type="textarea"
            :rows="4"
            placeholder="请输入维修结果描述"
          />
        </el-form-item>
        <el-form-item label="质保信息" prop="qualityAssurance">
          <el-input
            v-model="processFormData.qualityAssurance"
            placeholder="请输入质保信息"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="processDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleProcessSubmit" :loading="processing">确定</el-button>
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
const API_BASE = '/api/admin/maintenance-record'
const FIXED_ASSET_API = '/api/admin/fixed-asset'
const VEHICLE_ASSET_API = '/api/admin/vehicle-asset'
const USER_API = '/api/admin/user'

// 响应式数据
const loading = ref(false)
const dialogVisible = ref(false)
const processDialogVisible = ref(false)
const submitting = ref(false)
const processing = ref(false)
const formRef = ref()
const processFormRef = ref()
const tableData = ref([])
const currentProcessRecord = ref(null)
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
  reportUserId: null,
  reportDepartment: '',
  reportDate: null,
  problemDesc: '',
  maintenanceType: '',
  maintenanceVendor: '',
  cost: null,
  startDate: null,
  endDate: null,
  status: '待处理',
  resultDesc: '',
  qualityAssurance: '',
  remark: ''
})

// 处理表单数据
const processFormData = reactive({
  id: null,
  status: '',
  resultDesc: '',
  qualityAssurance: ''
})

// 表单验证规则
const formRules = {
  recordNo: [{ required: true, message: '请输入维修单号', trigger: 'blur' }],
  assetId: [{ required: true, message: '请输入资产ID', trigger: 'blur' }],
  assetType: [{ required: true, message: '请选择资产类型', trigger: 'change' }],
  reportUserId: [{ required: true, message: '请输入报修人ID', trigger: 'blur' }],
  reportDepartment: [{ required: true, message: '请输入报修部门', trigger: 'blur' }],
  reportDate: [{ required: true, message: '请选择报修日期', trigger: 'change' }],
  problemDesc: [{ required: true, message: '请输入问题描述', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 处理表单验证规则
const processFormRules = {
  status: [{ required: true, message: '请选择处理结果', trigger: 'change' }],
  resultDesc: [{ required: true, message: '请输入维修结果描述', trigger: 'blur' }]
}

// 计算属性
const dialogTitle = computed(() => formData.id ? '编辑维修记录' : '新增维修记录')

// 状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    '待处理': 'warning',
    '处理中': 'primary',
    '已完成': 'success',
    '已取消': 'danger'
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

// 格式化货币
const formatCurrency = (amount) => {
  if (!amount) return '-'
  return '¥' + Number(amount).toLocaleString()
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

// 获取资产名称或车牌号
const getAssetNameOrPlate = (record) => {
  if (!record.assetId || !record.assetType) return '-'
  
  if (record.assetType === 'FIXED') {
    const fixedAsset = fixedAssetOptions.value.find(asset => asset.id === record.assetId)
    return fixedAsset ? fixedAsset.assetName : `资产ID: ${record.assetId}`
  } else if (record.assetType === 'VEHICLE') {
    const vehicleAsset = vehicleAssetOptions.value.find(asset => asset.id === record.assetId)
    return vehicleAsset ? vehicleAsset.licensePlate : `车辆ID: ${record.assetId}`
  }
  return '-'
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

// 获取维修记录列表
const fetchMaintenanceRecords = async () => {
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
    
    if (searchForm.assetType) {
      data = data.filter(item => item.assetType === searchForm.assetType)
    }
    
    if (searchForm.status) {
      data = data.filter(item => item.status === searchForm.status)
    }
    
    // 处理数据，添加资产编号、资产名称、用户工号和用户姓名
    data = data.map(item => ({
      ...item,
      assetCode: getAssetCode(item),
      assetName: getAssetName(item),
      employeeId: getEmployeeId(item.reportUserId),
      reportUserName: getUserName(item.reportUserId)
    }))
    
    // 应用分页
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = data.slice(start, end)
    pagination.total = data.length
  } catch (error) {
    console.error('获取维修记录列表失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  fetchMaintenanceRecords()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchMaintenanceRecords()
}

// 当前页改变
const handleCurrentChange = (current) => {
  pagination.current = current
  fetchMaintenanceRecords()
}

// 新增维修记录
const handleAdd = () => {
  Object.keys(formData).forEach(key => {
    if (key === 'status') {
      formData[key] = '待处理'
    } else if (key === 'assetType') {
      formData[key] = 'FIXED'
    } else {
      formData[key] = null
    }
  })
  dialogVisible.value = true
}

// 编辑维修记录
const handleEdit = (row) => {
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 处理维修记录
const handleProcess = (row) => {
  currentProcessRecord.value = row
  processFormData.id = row.id
  processFormData.status = row.status === '待处理' ? '处理中' : row.status
  processFormData.resultDesc = row.resultDesc || ''
  processFormData.qualityAssurance = row.qualityAssurance || ''
  processDialogVisible.value = true
}

// 删除维修记录
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条维修记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`${API_BASE}/${id}`)
    ElMessage.success('删除成功')
    fetchMaintenanceRecords()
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
    fetchMaintenanceRecords()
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

// 提交处理表单
const handleProcessSubmit = async () => {
  if (!processFormRef.value) return
  
  try {
    await processFormRef.value.validate()
    processing.value = true
    
    // 更新维修记录状态
    const updateData = {
      id: processFormData.id,
      status: processFormData.status,
      resultDesc: processFormData.resultDesc,
      qualityAssurance: processFormData.qualityAssurance
    }
    
    await axios.put(API_BASE, updateData)
    ElMessage.success('处理成功')
    processDialogVisible.value = false
    fetchMaintenanceRecords()
  } catch (error) {
    if (error.response) {
      ElMessage.error(error.response.data.message || '处理失败')
    } else if (error !== 'cancel') {
      console.error('处理失败:', error)
    }
  } finally {
    processing.value = false
  }
}

// 初始化
onMounted(async () => {
  // 先加载资产和用户数据，再加载维修记录
  await Promise.all([fetchAssets(), fetchUsers()])
  await fetchMaintenanceRecords()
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