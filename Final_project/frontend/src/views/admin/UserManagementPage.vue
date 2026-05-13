<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">新增用户</el-button>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-area">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchForm.keyword"
              placeholder="搜索用户名/真实姓名/工号"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.department"
              placeholder="按部门筛选"
              clearable
              @change="handleSearch"
            >
              <el-option
                v-for="dept in departmentOptions"
                :key="dept"
                :label="dept"
                :value="dept"
              />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.status"
              placeholder="按状态筛选"
              clearable
              @change="handleSearch"
            >
              <el-option label="待审查" :value="0" />
              <el-option label="正常" :value="1" />
              <el-option label="停用" :value="2" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-col>
        </el-row>
      </div>
      
      <el-table :data="filteredTableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="employeeId" label="工号" />
        <el-table-column prop="department" label="部门" />
        <el-table-column prop="role" label="角色">
            <template #default="scope">
                {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
            </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
            <template #default="scope">
                <el-tag v-if="scope.row.status === 0" type="warning">待审查</el-tag>
                <el-tag v-else-if="scope.row.status === 1" type="success">正常</el-tag>
                <el-tag v-else type="danger">停用</el-tag>
            </template>
        </el-table-column>
        
        <!-- 新增邮箱列 -->
        <el-table-column prop="email" label="邮箱" width="130">
            <template #default="scope">
                <span v-if="scope.row.email">{{ scope.row.email }}</span>
                <span v-else style="color: #999;">-</span>
            </template>
        </el-table-column>
        
        <!-- 新增手机号列 -->
        <el-table-column prop="phone" label="手机号" width="130">
            <template #default="scope">
                <span v-if="scope.row.phone">{{ scope.row.phone }}</span>
                <span v-else style="color: #999;">-</span>
            </template>
        </el-table-column>
        
        <!-- 新增职位列 -->
        <el-table-column prop="position" label="职位" >
            <template #default="scope">
                <span v-if="scope.row.position">{{ scope.row.position }}</span>
                <span v-else style="color: #999;">-</span>
            </template>
        </el-table-column>
        
        <el-table-column prop="lastLoginTime" label="最后登录时间" width="180" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="scope">
            <div v-if="scope.row.role === 'user'">
                <!-- 编辑按钮 -->
                <el-button 
                  v-if="scope.row.status === 1"
                    size="small" 
                    type="primary" 
                    @click="handleEdit(scope.row)">
                    编辑
                </el-button>
                <!-- 状态操作按钮 -->
                <el-button 
                    v-if="scope.row.status === 0 || scope.row.status === 2"
                    size="small" 
                    type="success" 
                    @click="handleStatus(scope.row, 1)">
                    通过/启用
                </el-button>
                <el-button 
                    v-if="scope.row.status === 1"
                    size="small" 
                    type="danger" 
                    @click="handleStatus(scope.row, 2)">
                    停用
                </el-button>
                <el-button 
                    v-if="scope.row.status === 2"
                    size="small" 
                    type="warning" 
                    @click="handleStatus(scope.row, 0)">
                    恢复待审
                </el-button>
                <el-button 
                    v-if="scope.row.status === 2"
                    size="small" 
                    type="danger" 
                    @click="handleDelete(scope.row)">
                    删除
                </el-button>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增用户对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="新增用户"
      width="600px"
      :before-close="handleClose"
    >
      <el-form
        ref="addFormRef"
        :model="addFormData"
        :rules="addFormRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addFormData.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="addFormData.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="addFormData.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="addFormData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addFormData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="部门" prop="department">
          <el-input v-model="addFormData.department" placeholder="请输入部门" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 编辑用户对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      :title="`编辑用户 - ${editFormData.realName || editFormData.username}`"
      width="600px"
      :before-close="handleEditClose"
    >
      <el-form
        ref="editFormRef"
        :model="editFormData"
        :rules="editFormRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editFormData.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editFormData.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editFormData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editFormData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="部门" prop="department">
          <el-input v-model="editFormData.department" placeholder="请输入部门" />
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="editFormData.position" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="密码重置">
          <el-button 
            type="warning" 
            @click="handleResetPassword"
            :loading="resettingPassword">
            重置密码为123456
          </el-button>
          <span style="margin-left: 10px; color: #999;">点击重置用户登录密码</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleEditClose">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit" :loading="editing">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const tableData = ref([])
const filteredTableData = ref([])
const loading = ref(false)
const addDialogVisible = ref(false)
const editDialogVisible = ref(false)
const submitting = ref(false)
const editing = ref(false)
const resettingPassword = ref(false)
const addFormRef = ref(null)
const editFormRef = ref(null)

// 搜索表单
const searchForm = ref({
  keyword: '',
  department: '',
  status: ''
})

// 新增用户表单
const addFormData = ref({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  department: ''
})

// 编辑用户表单
const editFormData = ref({
  id: null,
  username: '',
  realName: '',
  email: '',
  phone: '',
  department: '',
  position: ''
})

// 新增表单验证规则
const addFormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
 
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
  ],
  department: [{ required: true, message: '请输入部门', trigger: 'blur' }]
}

// 编辑表单验证规则
const editFormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    
  ],
  department: [{ required: true, message: '请输入部门', trigger: 'blur' }]
}

// 部门选项（从现有数据中提取）
const departmentOptions = computed(() => {
  const departments = new Set()
  tableData.value.forEach(user => {
    if (user.department) {
      departments.add(user.department)
    }
  })
  return Array.from(departments)
})

// 获取当前管理员ID
const getCurrentAdminId = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    return user.id
  }
  return null
}

// 获取用户列表
const fetchData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/admin/user/list')
    if (res.data.code === 200) {
      tableData.value = res.data.data
      filteredTableData.value = res.data.data
    } else {
      ElMessage.error(res.data.message || '获取用户列表失败')
    }
  } catch (e) {
    ElMessage.error('请求失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  let data = [...tableData.value]
  
  // 关键词搜索（用户名、真实姓名、工号）
  if (searchForm.value.keyword) {
    const keyword = searchForm.value.keyword.toLowerCase()
    data = data.filter(user => 
      (user.username && user.username.toLowerCase().includes(keyword)) ||
      (user.realName && user.realName.toLowerCase().includes(keyword)) ||
      (user.employeeId && user.employeeId.includes(keyword))
    )
  }
  
  // 部门筛选
  if (searchForm.value.department) {
    data = data.filter(user => user.department === searchForm.value.department)
  }
  
  // 状态筛选
  if (searchForm.value.status !== '') {
    data = data.filter(user => user.status === searchForm.value.status)
  }
  
  filteredTableData.value = data
}

// 重置搜索
const handleReset = () => {
  searchForm.value = {
    keyword: '',
    department: '',
    status: ''
  }
  filteredTableData.value = tableData.value
}

// 状态变更处理
const handleStatus = async (row, status) => {
  const adminId = getCurrentAdminId()
  if (!adminId) {
    ElMessage.error('无法获取管理员ID')
    return
  }
  
  try {
    const res = await axios.put(`/api/admin/user/status/${row.id}`, null, {
      params: {
        status: status,
        adminId: adminId
      }
    })
    
    if (res.data.code === 200) {
      ElMessage.success('状态更新成功')
      fetchData() // 刷新列表
    } else {
      ElMessage.error(res.data.message || '更新失败')
    }
  } catch (e) {
    ElMessage.error('请求失败')
  }
}

// 删除用户
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${row.realName || row.username}" 吗？此操作不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    const adminId = getCurrentAdminId()
    if (!adminId) {
      ElMessage.error('无法获取管理员ID')
      return
    }
    
    const res = await axios.delete(`/api/admin/user/${row.id}`, {
      params: { adminId: adminId }
    })
    
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchData() // 刷新列表
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 打开新增用户对话框
const handleAdd = () => {
  addFormData.value = {
    username: '',
    password: '',
    realName: '',
    email: '',
    phone: '',
    department: ''
  }
  addDialogVisible.value = true
}

// 提交新增用户
const handleSubmit = async () => {
  if (!addFormRef.value) return
  
  await addFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      const res = await axios.post('/api/admin/user/add', addFormData.value)
      if (res.data.code === 200) {
        ElMessage.success('新增用户成功')
        addDialogVisible.value = false
        fetchData() // 刷新列表
      } else {
        ElMessage.error(res.data.message || '新增用户失败')
      }
    } catch (e) {
      ElMessage.error('请求失败')
    } finally {
      submitting.value = false
    }
  })
}

// 关闭对话框
const handleClose = () => {
  addDialogVisible.value = false
  if (addFormRef.value) {
    addFormRef.value.clearValidate()
  }
}

// 打开编辑用户对话框
const handleEdit = (row) => {
  editFormData.value = {
    id: row.id,
    username: row.username || '',
    realName: row.realName || '',
    email: row.email || '',
    phone: row.phone || '',
    department: row.department || '',
    position: row.position || ''
  }
  editDialogVisible.value = true
}

// 提交编辑用户信息
const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    editing.value = true
    try {
      const adminId = getCurrentAdminId()
      if (!adminId) {
        ElMessage.error('无法获取管理员ID')
        return
      }
      
      const res = await axios.put(`/api/admin/user/${editFormData.value.id}`, editFormData.value, {
        params: { adminId: adminId }
      })
      
      if (res.data.code === 200) {
        ElMessage.success('用户信息更新成功')
        editDialogVisible.value = false
        fetchData() // 刷新列表
      } else {
        ElMessage.error(res.data.message || '更新失败')
      }
    } catch (e) {
      ElMessage.error('请求失败')
    } finally {
      editing.value = false
    }
  })
}

// 重置密码
const handleResetPassword = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要将用户 "${editFormData.value.realName || editFormData.value.username}" 的密码重置为"123456"吗？`,
      '密码重置确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    resettingPassword.value = true
    const adminId = getCurrentAdminId()
    if (!adminId) {
      ElMessage.error('无法获取管理员ID')
      return
    }
    
    const res = await axios.put(`/api/admin/user/${editFormData.value.id}/reset-password`, null, {
      params: { adminId: adminId }
    })
    
    if (res.data.code === 200) {
      ElMessage.success('密码重置成功')
    } else {
      ElMessage.error(res.data.message || '密码重置失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('密码重置失败')
    }
  } finally {
    resettingPassword.value = false
  }
}

// 关闭编辑对话框
const handleEditClose = () => {
  editDialogVisible.value = false
  if (editFormRef.value) {
    editFormRef.value.clearValidate()
  }
}

onMounted(() => {
  fetchData()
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

:deep(.el-table .cell) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>