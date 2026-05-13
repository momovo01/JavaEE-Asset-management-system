<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资产申报/维修记录</span>
          <div>
            <el-radio-group v-model="activeTab" @change="handleTabChange">
              <el-radio-button label="apply">申报</el-radio-button>
              <el-radio-button label="maintenance">维修</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchForm.keyword"
              :placeholder="activeTab === 'apply' ? '按申报单号或资产名称搜索' : '按维修单号或资产名称搜索'"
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
              placeholder="资产类型"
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
              :placeholder="activeTab === 'apply' ? '按申报状态筛选' : '按维修状态筛选'"
              style="width: 100%"
              clearable
              @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option 
                v-for="status in statusOptions" 
                :key="status.value" 
                :label="status.label" 
                :value="status.value" 
              />
            </el-select>
          </el-col>
          <el-col :span="2">
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </el-col>
          <el-col :span="2">
            <el-button @click="handleReset">重置</el-button>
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
        <el-table-column prop="recordNo" :label="activeTab === 'apply' ? '申报单号' : '维修单号'" width="150" align="center" />
        <el-table-column prop="assetType" label="资产类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.assetType === 'FIXED' ? 'primary' : 'success'">
              {{ row.assetType === 'FIXED' ? '固定资产' : '车辆资产' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assetName" label="资产名称" min-width="120">
          <template #default="{ row }">
            {{ row.assetName }}
          </template>
        </el-table-column>
        <el-table-column prop="assetCode" label="资产编号/车牌号" width="120" align="center">
          <template #default="{ row }">
            {{ row.assetType === 'FIXED' ? row.assetCode : row.licensePlate }}
          </template>
        </el-table-column>
        <el-table-column prop="department" :label="activeTab === 'apply' ? '领用部门' : '申报部门'" width="120" align="center" />
        <el-table-column prop="date" :label="activeTab === 'apply' ? '领用日期' : '申报日期'" width="120" align="center">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
        <el-table-column v-if="activeTab === 'apply'" prop="expectedReturnDate" label="预计归还" width="120" align="center">
          <template #default="{ row }">
            {{ formatDate(row.expectedReturnDate) }}
          </template>
        </el-table-column>
        <el-table-column v-if="activeTab === 'maintenance'" prop="problemDesc" label="问题描述" min-width="150" show-overflow-tooltip />
        <el-table-column v-if="activeTab === 'apply'" prop="purpose" label="领用用途" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approvalOpinion" label="审批意见" min-width="120" show-overflow-tooltip />
        <el-table-column prop="approvalTime" label="审批时间" width="150" align="center">
          <template #default="{ row }">
            {{ formatDateTime(row.approvalTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '审批中' || row.status === '待处理'"
              type="primary"
              link
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === '审批中' || row.status === '待处理'"
              type="danger"
              link
              @click="handleDelete(row.id)"
            >
              {{ activeTab === 'apply' ? '撤销' : '取消' }}
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页控件 -->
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

    <!-- 申报编辑对话框 -->
    <el-dialog
      v-if="activeTab === 'apply'"
      v-model="applyDialogVisible"
      title="编辑申报"
      width="800px"
      :before-close="handleClose"
    >
      <el-form
        ref="applyFormRef"
        :model="applyFormData"
        :rules="applyFormRules"
        label-width="100px"
        :disabled="submitting"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="资产类型" prop="assetType">
              <el-input v-model="applyFormData.assetTypeDisplay" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资产名称" prop="assetName">
              <el-input v-model="applyFormData.assetName" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="applyFormData.assetType === 'FIXED' ? '资产编号' : '车牌号'" prop="assetCode">
              <el-input v-model="applyFormData.assetCodeDisplay" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="领用部门" prop="borrowDepartment">
              <el-input v-model="applyFormData.borrowDepartment" placeholder="请输入领用部门" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="领用日期" prop="borrowDate">
              <el-date-picker
                v-model="applyFormData.borrowDate"
                type="date"
                placeholder="选择领用日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计归还" prop="expectedReturnDate">
              <el-date-picker
                v-model="applyFormData.expectedReturnDate"
                type="date"
                placeholder="选择预计归还日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="领用用途" prop="purpose">
              <el-input
                v-model="applyFormData.purpose"
                type="textarea"
                :rows="3"
                placeholder="请输入详细的领用用途"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="applyFormData.remark"
                type="textarea"
                :rows="2"
                placeholder="请输入备注信息"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <template #footer>
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleApplySubmit" :loading="submitting">
          更新
        </el-button>
      </template>
    </el-dialog>

    <!-- 维修编辑对话框 -->
    <el-dialog
      v-if="activeTab === 'maintenance'"
      v-model="maintenanceDialogVisible"
      title="编辑维修"
      width="800px"
      :before-close="handleClose"
    >
      <el-form
        ref="maintenanceFormRef"
        :model="maintenanceFormData"
        :rules="maintenanceFormRules"
        label-width="100px"
        :disabled="submitting"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="资产类型" prop="assetType">
              <el-input v-model="maintenanceFormData.assetTypeDisplay" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资产名称" prop="assetName">
              <el-input v-model="maintenanceFormData.assetName" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="maintenanceFormData.assetType === 'FIXED' ? '资产编号' : '车牌号'" prop="assetCode">
              <el-input v-model="maintenanceFormData.assetCodeDisplay" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申报部门" prop="reportDepartment">
              <el-input v-model="maintenanceFormData.reportDepartment" placeholder="请输入申报部门" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申报日期" prop="reportDate">
              <el-date-picker
                v-model="maintenanceFormData.reportDate"
                type="date"
                placeholder="选择申报日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="问题描述" prop="problemDesc">
              <el-input
                v-model="maintenanceFormData.problemDesc"
                type="textarea"
                :rows="3"
                placeholder="请输入详细的问题描述"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修类型" prop="maintenanceType">
              <el-select v-model="maintenanceFormData.maintenanceType" placeholder="请选择维修类型" style="width: 100%">
                <el-option label="日常维护" value="日常维护" />
                <el-option label="故障维修" value="故障维修" />
                <el-option label="定期保养" value="定期保养" />
                <el-option label="紧急维修" value="紧急维修" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修厂商" prop="maintenanceVendor">
              <el-input v-model="maintenanceFormData.maintenanceVendor" placeholder="请输入维修厂商" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="maintenanceFormData.remark"
                type="textarea"
                :rows="2"
                placeholder="请输入备注信息"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <template #footer>
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleMaintenanceSubmit" :loading="submitting">
          更新
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// API基础路径
const API_BASE = '/api/admin/asset-borrow'
const MAINTENANCE_API = '/api/admin/maintenance-record'
const FIXED_ASSET_API = '/api/admin/fixed-asset'
const VEHICLE_ASSET_API = '/api/admin/vehicle-asset'

// 响应式数据
const loading = ref(false)
const activeTab = ref('apply')
const applyDialogVisible = ref(false)
const maintenanceDialogVisible = ref(false)
const submitting = ref(false)
const applyFormRef = ref()
const maintenanceFormRef = ref()
const tableData = ref([])
const fixedAssetOptions = ref([])
const vehicleAssetOptions = ref([])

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

// 申报表单数据
const applyFormData = reactive({
  id: null,
  recordNo: '',
  assetId: null,
  assetType: '',
  assetName: '',
  assetCode: '',
  licensePlate: '',
  borrowDepartment: '',
  borrowDate: null,
  expectedReturnDate: null,
  purpose: '',
  status: '',
  remark: ''
})

// 维修表单数据
const maintenanceFormData = reactive({
  id: null,
  recordNo: '',
  assetId: null,
  assetType: '',
  assetName: '',
  assetCode: '',
  licensePlate: '',
  reportDepartment: '',
  reportDate: null,
  problemDesc: '',
  maintenanceType: '',
  maintenanceVendor: '',
  status: '',
  remark: ''
})

// 状态选项
const statusOptions = computed(() => {
  if (activeTab.value === 'apply') {
    return [
      { label: '审批中', value: '审批中' },
      { label: '已批准', value: '已批准' },
      { label: '已拒绝', value: '已拒绝' },
      { label: '使用中', value: '使用中' },
      { label: '已归还', value: '已归还' },
      { label: '超期未还', value: '超期未还' }
    ]
  } else {
    return [
      { label: '待处理', value: '待处理' },
      { label: '处理中', value: '处理中' },
      { label: '已完成', value: '已完成' },
      { label: '已取消', value: '已取消' }
    ]
  }
})

// 申报表单验证规则
const applyFormRules = {
  borrowDepartment: [{ required: true, message: '请输入领用部门', trigger: 'blur' }],
  borrowDate: [{ required: true, message: '请选择领用日期', trigger: 'change' }],
  expectedReturnDate: [{ required: true, message: '请选择预计归还日期', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入领用用途', trigger: 'blur' }]
}

// 维修表单验证规则
const maintenanceFormRules = {
  reportDepartment: [{ required: true, message: '请输入申报部门', trigger: 'blur' }],
  reportDate: [{ required: true, message: '请选择申报日期', trigger: 'change' }],
  problemDesc: [{ required: true, message: '请输入问题描述', trigger: 'blur' }],
  maintenanceType: [{ required: true, message: '请选择维修类型', trigger: 'change' }]
}

// 状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    '审批中': 'warning',
    '已批准': 'success',
    '已拒绝': 'danger',
    '使用中': 'primary',
    '已归还': 'info',
    '超期未还': 'danger',
    '待处理': 'warning',
    '处理中': 'primary',
    '已完成': 'success',
    '已取消': 'danger'
  }
  return typeMap[status] || 'info'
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

// 获取资产列表
const fetchAssets = async () => {
  try {
    const [fixedResponse, vehicleResponse] = await Promise.all([
      axios.get(`${FIXED_ASSET_API}/list`),
      axios.get(`${VEHICLE_ASSET_API}/list`)
    ])
    fixedAssetOptions.value = fixedResponse.data.data || []
    vehicleAssetOptions.value = vehicleResponse.data.data || []
  } catch (error) {
    console.error('获取资产列表失败:', error)
    ElMessage.error('获取资产列表失败')
  }
}

// 获取记录列表
const fetchRecords = async () => {
  loading.value = true
  try {
    let data = []
    
    if (activeTab.value === 'apply') {
      // 获取申报记录
      const response = await axios.get(`${API_BASE}/list`)
      data = response.data.data || []
      
      // 过滤当前用户的申报记录
      const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
      data = data.filter(record => record.borrowUserId === currentUser.id)
      
      // 处理资产信息显示
      data = data.map(record => {
        let assetInfo = {}
        if (record.assetType === 'FIXED') {
          const asset = fixedAssetOptions.value.find(a => a.id === record.assetId)
          assetInfo = {
            assetName: asset ? asset.assetName : '未知资产',
            assetCode: asset ? asset.assetCode : '-',
            licensePlate: '-',
            department: record.borrowDepartment,
            date: record.borrowDate
          }
        } else {
          const asset = vehicleAssetOptions.value.find(v => v.id === record.assetId)
          assetInfo = {
            assetName: asset ? `${asset.brand} ${asset.model}` : '未知车辆',
            assetCode: '-',
            licensePlate: asset ? asset.licensePlate : '-',
            department: record.borrowDepartment,
            date: record.borrowDate
          }
        }
        return { ...record, ...assetInfo }
      })
    } else {
      // 获取维修记录
      const response = await axios.get(`${MAINTENANCE_API}/list`)
      data = response.data.data || []
      
      // 过滤当前用户的维修记录
      const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
      data = data.filter(record => record.reportUserId === currentUser.id)
      
      // 处理资产信息显示
      data = data.map(record => {
        let assetInfo = {}
        if (record.assetType === 'FIXED') {
          const asset = fixedAssetOptions.value.find(a => a.id === record.assetId)
          assetInfo = {
            assetName: asset ? asset.assetName : '未知资产',
            assetCode: asset ? asset.assetCode : '-',
            licensePlate: '-',
            department: record.reportDepartment,
            date: record.reportDate
          }
        } else {
          const asset = vehicleAssetOptions.value.find(v => v.id === record.assetId)
          assetInfo = {
            assetName: asset ? `${asset.brand} ${asset.model}` : '未知车辆',
            assetCode: '-',
            licensePlate: asset ? asset.licensePlate : '-',
            department: record.reportDepartment,
            date: record.reportDate
          }
        }
        return { ...record, ...assetInfo }
      })
    }
    
    // 应用搜索过滤
    if (searchForm.keyword) {
      data = data.filter(record => {
        const keyword = searchForm.keyword.toLowerCase()
        return (
          (record.recordNo && record.recordNo.toLowerCase().includes(keyword)) ||
          (record.assetName && record.assetName.toLowerCase().includes(keyword))
        )
      })
    }
    
    // 按资产类型筛选
    if (searchForm.assetType) {
      data = data.filter(record => record.assetType === searchForm.assetType)
    }
    
    // 按状态筛选
    if (searchForm.status) {
      data = data.filter(record => record.status === searchForm.status)
    }
    
    // 应用分页
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = data.slice(start, end)
    pagination.total = data.length
  } catch (error) {
    console.error('获取记录失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 选项卡切换
const handleTabChange = () => {
  pagination.current = 1
  fetchRecords()
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  fetchRecords()
}

// 重置搜索
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.assetType = ''
  searchForm.status = ''
  pagination.current = 1
  fetchRecords()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchRecords()
}

// 当前页改变
const handleCurrentChange = (current) => {
  pagination.current = current
  fetchRecords()
}

// 编辑记录
const handleEdit = (row) => {
  if (activeTab.value === 'apply') {
    Object.assign(applyFormData, row)
    applyFormData.assetTypeDisplay = applyFormData.assetType === 'FIXED' ? '固定资产' : '车辆资产'
    applyFormData.assetCodeDisplay = applyFormData.assetType === 'FIXED' ? applyFormData.assetCode : applyFormData.licensePlate
    applyDialogVisible.value = true
  } else {
    Object.assign(maintenanceFormData, row)
    maintenanceFormData.assetTypeDisplay = maintenanceFormData.assetType === 'FIXED' ? '固定资产' : '车辆资产'
    maintenanceFormData.assetCodeDisplay = maintenanceFormData.assetType === 'FIXED' ? maintenanceFormData.assetCode : maintenanceFormData.licensePlate
    maintenanceDialogVisible.value = true
  }
}

// 删除记录
const handleDelete = async (id) => {
  try {
    const action = activeTab.value === 'apply' ? '撤销' : '取消'
    await ElMessageBox.confirm(`确定要${action}这条记录吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    if (activeTab.value === 'apply') {
      await axios.delete(`${API_BASE}/${id}`)
    } else {
      await axios.delete(`${MAINTENANCE_API}/${id}`)
    }
    
    ElMessage.success(`${action}成功`)
    fetchRecords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 提交申报表单
const handleApplySubmit = async () => {
  try {
    await applyFormRef.value.validate()
    submitting.value = true
    
    // 更新申报
    await axios.put(API_BASE, applyFormData)
    ElMessage.success('更新成功')
    
    applyDialogVisible.value = false
    fetchRecords()
  } catch (error) {
    if (error.response) {
      ElMessage.error(error.response.data.message || '操作失败')
    } else if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

// 提交维修表单
const handleMaintenanceSubmit = async () => {
  try {
    await maintenanceFormRef.value.validate()
    submitting.value = true
    
    // 更新维修
    await axios.put(MAINTENANCE_API, maintenanceFormData)
    ElMessage.success('更新成功')
    
    maintenanceDialogVisible.value = false
    fetchRecords()
  } catch (error) {
    if (error.response) {
      ElMessage.error(error.response.data.message || '操作失败')
    } else if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

// 关闭对话框
const handleClose = () => {
  if (!submitting.value) {
    applyDialogVisible.value = false
    maintenanceDialogVisible.value = false
    applyFormRef.value?.clearValidate()
    maintenanceFormRef.value?.clearValidate()
  }
}

// 初始化
onMounted(async () => {
  await fetchAssets()
  await fetchRecords()
})
</script>

<style scoped>
.page-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-area {
  margin-bottom: 16px;
}

.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-table .cell) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>