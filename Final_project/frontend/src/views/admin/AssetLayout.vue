<template>
  <el-container class="asset-layout">
    <el-aside width="220px" class="asset-aside">
      <div class="logo">固定资产管理系统</div>
      <el-menu
        :default-active="activeMenu"
        class="asset-menu"
        @select="handleSelect"
        router
      >
        <el-menu-item index="/asset/fixed">
          <span>固定资产管理</span>
        </el-menu-item>
        <el-menu-item index="/asset/vehicle">
          <span>车辆资产管理</span>
        </el-menu-item>
        <el-menu-item index="/asset/borrow">
          <span>资产领用记录</span>
        </el-menu-item>
        <el-menu-item index="/asset/maintenance">
          <span>维修记录管理</span>
        </el-menu-item>
        <el-menu-item index="/asset/user">
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/asset/report">
          <span>资产统计报表</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="asset-header">
        <div class="header-left">
          <span>资产管理中心</span>
        </div>
        <div class="header-right">
          <span class="user-name">{{ userName }}</span>
          <el-button type="text" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="asset-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => {
  if (route.path.startsWith('/asset/')) {
    return route.path
  }
  return '/asset/fixed'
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
  background-image: url('../public/summer2.png'); 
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
  background: #ffffff;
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

