<template>
  <el-container class="asset-layout">
    <el-aside width="220px" class="asset-aside">
      <div class="logo">固定资产申报系统</div>
      <el-menu
        :default-active="activeMenu"
        class="asset-menu"
        @select="handleSelect"
        router
      >
        <el-menu-item index="/user-asset/fixed-apply">
          <span>固定资产申报</span>
        </el-menu-item>
        <el-menu-item index="/user-asset/vehicle-apply">
          <span>车辆资产申报</span>
        </el-menu-item>
        <el-menu-item index="/user-asset/apply-record">
          <span>资产申报记录</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="asset-header">
        <div class="header-left">
          <span>资产申报中心</span>
        </div>
        <div class="header-right">
          <span class="user-name">{{ userName }}</span>
          <el-button type="text" @click="openProfileDialog">修改信息</el-button>
          <el-button type="text" @click="logout">退出登录</el-button>
        </div>
      </el-header>

      <!-- 个人信息修改对话框 -->
      <el-dialog
        v-model="profileDialogVisible"
        title="修改个人信息"
        width="500px"
        :before-close="handleProfileClose"
      >
        <el-form
          ref="profileFormRef"
          :model="profileFormData"
          :rules="profileFormRules"
          label-width="100px"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="profileFormData.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="profileFormData.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="profileFormData.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="profileFormData.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="部门" prop="department">
            <el-input v-model="profileFormData.department" placeholder="请输入部门" />
          </el-form-item>
          <el-form-item label="职位" prop="position">
            <el-input v-model="profileFormData.position" placeholder="请输入职位" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input 
              v-model="profileFormData.password" 
              type="password" 
              placeholder="留空则不修改密码" 
              show-password
            />
            <span style="color: #999; font-size: 12px;">忘记密码可找管理员重置密码</span>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="handleProfileClose">取消</el-button>
          <el-button type="primary" @click="handleProfileSubmit" :loading="profileSubmitting">
            确定
          </el-button>
        </template>
      </el-dialog>

      <el-main class="asset-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 个人信息修改相关变量
const profileDialogVisible = ref(false)
const profileSubmitting = ref(false)
const profileFormRef = ref(null)
const profileFormData = ref({
  id: null,
  username: '',
  realName: '',
  email: '',
  phone: '',
  department: '',
  position: '',
  password: ''
})

// 表单验证规则
const profileFormRules = {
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

const activeMenu = computed(() => {
  if (route.path.startsWith('/user-asset/')) {
    return route.path
  }
  return '/user-asset/fixed-apply'
})

const userName = computed(() => {
  const userStr = localStorage.getItem('user')
  if (!userStr) return ''
  try {
    const user = JSON.parse(userStr)
    return user.realName || user.username || ''
  } catch {
    return ''
  }
})

// 获取当前用户信息
const getCurrentUser = () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) return null
  try {
    return JSON.parse(userStr)
  } catch {
    return null
  }
}

// 打开个人信息修改对话框
const openProfileDialog = () => {
  const currentUser = getCurrentUser()
  if (!currentUser) {
    ElMessage.error('无法获取用户信息')
    return
  }

  profileFormData.value = {
    id: currentUser.id,
    username: currentUser.username || '',
    realName: currentUser.realName || '',
    email: currentUser.email || '',
    phone: currentUser.phone || '',
    department: currentUser.department || '',
    position: currentUser.position || '',
    password: ''
  }
  profileDialogVisible.value = true
}

// 提交个人信息修改
const handleProfileSubmit = async () => {
  if (!profileFormRef.value) return
  
  await profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    profileSubmitting.value = true
    try {
      const res = await fetch('/api/admin/user/profile', {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(profileFormData.value)
      })
      
      const result = await res.json()
      
      if (result.code === 200) {
        ElMessage.success('个人信息更新成功')
        
        // 更新本地存储的用户信息
        const currentUser = getCurrentUser()
        if (currentUser) {
          // 更新用户信息（不包含密码）
          const updatedUser = {
            ...currentUser,
            username: profileFormData.value.username,
            realName: profileFormData.value.realName,
            email: profileFormData.value.email,
            phone: profileFormData.value.phone,
            department: profileFormData.value.department,
            position: profileFormData.value.position
          }
          localStorage.setItem('user', JSON.stringify(updatedUser))
        }
        
        profileDialogVisible.value = false
      } else {
        ElMessage.error(result.message || '更新失败')
      }
    } catch (e) {
      ElMessage.error('请求失败')
    } finally {
      profileSubmitting.value = false
    }
  })
}

// 关闭个人信息对话框
const handleProfileClose = () => {
  profileDialogVisible.value = false
  if (profileFormRef.value) {
    profileFormRef.value.clearValidate()
  }
}

const handleSelect = (index) => {
  router.push(index)
}

const logout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.asset-layout {
  height: 100vh;
  width: 100vw;
}

.asset-aside {
  background-image: url('../public/autumn2.png'); 
  background-size: cover;     
  background-position: center; 
  background-repeat: no-repeat; 
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.asset-menu {
  border-right: none;
  background-color: rgba(0, 0, 0, 0);
}

.asset-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-weight: 500;
}

.asset-main {
  padding: 16px;
  background-color: #f5f5f5;
}
</style>