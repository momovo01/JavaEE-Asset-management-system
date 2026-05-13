<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <span>固定资产管理系统</span>
        </div>
      </template>
      
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password/>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSubmit">登录</el-button>
          <el-button @click="$router.push('/register')">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = reactive({
  username: '',
  password: ''
})

const onSubmit = async () => {
  try {
    const res = await login(form)
    if (res.data.code === 200) {
        ElMessage.success('登录成功')
        const user = res.data.data
        localStorage.setItem('user', JSON.stringify(user))
        if (user.role === 'admin') {
          router.push('/asset')
        } else {
          router.push('/user-asset')
        }
    } else {
        ElMessage.error(res.data.message || '登录失败')
    }
  } catch (e) {
      ElMessage.error('登录请求失败')
  }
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
  width: 400px;
  background-color: rgba(255, 255, 255, 0.6);
}

.card-header {
  text-align: center;
  font-weight: bold;
}
</style>