<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>车辆资产管理</span>
          <el-button type="primary" @click="handleAdd">新增车辆资产</el-button>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-input
          v-model="searchForm.licensePlate"
          placeholder="按车牌号搜索"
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
          v-model="searchForm.vehicleType"
          placeholder="按车辆类型筛选"
          style="width: 200px; margin-left: 10px"
          clearable
          @change="handleSearch"
        >
          <el-option label="全部类型" :value="null" />
          <el-option
            v-for="type in vehicleTypeOptions"
            :key="type"
            :label="type"
            :value="type"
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
        <el-table-column prop="licensePlate" label="车牌号" width="120" align="center" />
        <el-table-column prop="vehicleType" label="车辆类型" width="100" align="center" />
        <el-table-column prop="brand" label="品牌" width="100" align="center" />
        <el-table-column prop="model" label="型号" width="120" align="center" />
        <el-table-column prop="color" label="颜色" width="80" align="center" />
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
        <el-table-column prop="engineNumber" label="发动机号" width="120" align="center" />
        <el-table-column prop="vin" label="车架号" width="150" align="center" />
        <el-table-column prop="fuelType" label="燃油类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getFuelTypeTag(row.fuelType)">{{ row.fuelType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="displacement" label="排量" width="80" align="center" />
        <el-table-column prop="mileage" label="里程数(km)" width="100" align="center">
          <template #default="{ row }">
            {{ row.mileage ? `${row.mileage} km` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="使用部门" width="120" align="center" />
        <el-table-column prop="insuranceExpiry" label="保险到期日" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.insuranceExpiry) }}
          </template>
        </el-table-column>
        <el-table-column prop="annualInspection" label="年检到期日" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.annualInspection) }}
          </template>
        </el-table-column>
        <el-table-column prop="nextMaintenanceDate" label="下次保养" width="110" align="center">
          <template #default="{ row }">
            {{ formatDate(row.nextMaintenanceDate) }}
          </template>
        </el-table-column>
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
            <el-form-item label="车牌号" prop="licensePlate">
              <el-input v-model="formData.licensePlate" placeholder="请输入车牌号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车辆类型" prop="vehicleType">
              <el-select v-model="formData.vehicleType" placeholder="请选择车辆类型" style="width: 100%">
                <el-option
                  v-for="type in vehicleTypeOptions"
                  :key="type"
                  :label="type"
                  :value="type"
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
            <el-form-item label="颜色" prop="color">
              <el-input v-model="formData.color" placeholder="请输入颜色" />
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
            <el-form-item label="发动机号" prop="engineNumber">
              <el-input v-model="formData.engineNumber" placeholder="请输入发动机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车架号" prop="vin">
              <el-input v-model="formData.vin" placeholder="请输入车架号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="燃油类型" prop="fuelType">
              <el-select v-model="formData.fuelType" placeholder="请选择燃油类型" style="width: 100%">
                <el-option label="汽油" value="汽油" />
                <el-option label="柴油" value="柴油" />
                <el-option label="电动" value="电动" />
                <el-option label="混动" value="混动" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排量" prop="displacement">
              <el-input v-model="formData.displacement" placeholder="请输入排量" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="里程数(km)" prop="mileage">
              <el-input-number
                v-model="formData.mileage"
                :min="0"
                :precision="2"
                placeholder="请输入里程数"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="空闲" value="空闲" />
                <el-option label="使用中" value="使用中" />
                <el-option label="维修中" value="维修中" />
                <el-option label="保养中" value="保养中" />
                <el-option label="报废" value="报废" />
              </el-select>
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
            <el-form-item label="保险到期日" prop="insuranceExpiry">
              <el-date-picker
                v-model="formData.insuranceExpiry"
                type="date"
                placeholder="选择保险到期日"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年检到期日" prop="annualInspection">
              <el-date-picker
                v-model="formData.annualInspection"
                type="date"
                placeholder="选择年检到期日"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次保养日期" prop="nextMaintenanceDate">
              <el-date-picker
                v-model="formData.nextMaintenanceDate"
                type="date"
                placeholder="选择下次保养日期"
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
const API_BASE = '/api/admin/vehicle-asset'

// 响应式数据
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const tableData = ref([])

// 车辆类型选项
const vehicleTypeOptions = ref([
  '轿车', 'SUV', 'MPV', '商务车', '货车', '客车', '工程车', 
  '特种车辆', '电动车', '混合动力车', '其他'
])

// 搜索表单
const searchForm = reactive({
  licensePlate: '',
  vehicleType: null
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
  licensePlate: '',
  vehicleType: '',
  brand: '',
  model: '',
  color: '',
  purchaseDate: null,
  purchasePrice: null,
  currentValue: null,
  engineNumber: '',
  vin: '',
  fuelType: '汽油',
  displacement: '',
  mileage: null,
  status: '空闲',
  userId: null,
  department: '',
  insuranceExpiry: null,
  annualInspection: null,
  nextMaintenanceDate: null,
  remark: ''
})

// 表单验证规则
const formRules = {
  assetCode: [{ required: true, message: '请输入资产编号', trigger: 'blur' }],
  licensePlate: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  vehicleType: [{ required: true, message: '请选择车辆类型', trigger: 'change' }],
  brand: [{ required: true, message: '请输入品牌', trigger: 'blur' }],
  model: [{ required: true, message: '请输入型号', trigger: 'blur' }],
  purchaseDate: [{ required: true, message: '请选择购买日期', trigger: 'change' }],
  purchasePrice: [{ required: true, message: '请输入购买价格', trigger: 'blur' }],
  vin: [{ required: true, message: '请输入车架号', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  department: [{ required: true, message: '请输入使用部门', trigger: 'blur' }]
}

// 计算属性
const dialogTitle = computed(() => formData.id ? '编辑车辆资产' : '新增车辆资产')

// 状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    '空闲': 'success',
    '使用中': 'primary',
    '维修中': 'warning',
    '保养中': 'info',
    '报废': 'danger'
  }
  return typeMap[status] || 'info'
}

// 燃油类型标签
const getFuelTypeTag = (fuelType) => {
  const typeMap = {
    '汽油': 'primary',
    '柴油': 'warning',
    '电动': 'success',
    '混动': 'info',
    '其他': 'default'
  }
  return typeMap[fuelType] || 'default'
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

// 获取车辆资产列表
const fetchVehicleAssets = async () => {
  loading.value = true
  try {
    const response = await axios.get(`${API_BASE}/list`)
    let data = response.data.data || []
    
    // 应用搜索过滤
    if (searchForm.licensePlate) {
      data = data.filter(item => 
        item.licensePlate && item.licensePlate.includes(searchForm.licensePlate)
      )
    }
    
    // 应用车辆类型筛选
    if (searchForm.vehicleType) {
      data = data.filter(item => item.vehicleType === searchForm.vehicleType)
    }
    
    // 应用分页
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = data.slice(start, end)
    pagination.total = data.length
  } catch (error) {
    console.error('获取车辆资产列表失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  fetchVehicleAssets()
}

// 重置搜索条件
const handleReset = () => {
  searchForm.licensePlate = ''
  searchForm.vehicleType = null
  pagination.current = 1
  fetchVehicleAssets()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchVehicleAssets()
}

// 当前页改变
const handleCurrentChange = (current) => {
  pagination.current = current
  fetchVehicleAssets()
}

// 新增车辆资产
const handleAdd = () => {
  Object.keys(formData).forEach(key => {
    if (key === 'status') {
      formData[key] = '空闲'
    } else if (key === 'fuelType') {
      formData[key] = '汽油'
    } else {
      formData[key] = null
    }
  })
  dialogVisible.value = true
}

// 编辑车辆资产
const handleEdit = (row) => {
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除车辆资产
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条车辆资产记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`${API_BASE}/${id}`)
    ElMessage.success('删除成功')
    fetchVehicleAssets()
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
    fetchVehicleAssets()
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
  await fetchVehicleAssets()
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