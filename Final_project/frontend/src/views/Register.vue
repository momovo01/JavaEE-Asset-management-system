<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <span>注册新用户</span>
        </div>
      </template>
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="部门" prop="department">
            <el-input v-model="form.department" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
            <el-select v-model="form.role" placeholder="请选择角色">
                <el-option label="管理员" value="admin" />
                <el-option label="普通用户" value="user" />
            </el-select>
        </el-form-item>
        <el-form-item v-if="form.role === 'admin'" label="注册口令" prop="adminToken">
            <el-input v-model="form.adminToken" placeholder="请输入管理员注册口令" />
            <span style="color: #5470c6; font-size: 12px;">！！管理员注册后无法轻易修改信息，请谨慎输入！！</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSubmit">注册</el-button>
          <el-button @click="$router.push('/login')">去登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const form = reactive({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  department: '',
  role: 'user',
  adminToken: ''
})

const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
    role: [{ required: true, message: '请选择角色', trigger: 'change' }],
    adminToken: [{ 
        required: true, 
        message: '请输入管理员口令', 
        trigger: 'blur',
        validator: (rule, value, callback) => {
            if (form.role === 'admin' && !value) {
                callback(new Error('管理员注册必须输入口令'))
            } else {
                callback()
            }
        }
    }]
}

const onSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
      if (valid) {
          try {
            const res = await register(form)
            if (res.data.code === 200) {
                ElMessage.success('注册成功')
                router.push('/login')
            } else {
                ElMessage.error(res.data.message || '注册失败')
            }
          } catch (e) {
              ElMessage.error('注册请求失败')
          }
      }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100vw;
  background-image: url('../public/spring.png'); 
  background-size: cover;     
  background-position: center; 
  background-repeat: no-repeat; 
}
.login-card {
  width: 500px;
  background-color: rgba(255, 255, 255, 0.6);
}
.card-header {
  text-align: center;
  font-weight: bold;
}
</style>
