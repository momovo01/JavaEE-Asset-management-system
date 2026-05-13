import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/asset',
    component: () => import('../views/admin/AssetLayout.vue'),
    redirect: '/asset/fixed',
    meta: { requiresAuth: true, roles: ['admin'] },
    children: [
      {
        path: 'fixed',
        name: 'FixedAsset',
        component: () => import('../views/admin/FixedAssetPage.vue'),
        meta: { requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'vehicle',
        name: 'VehicleAsset',
        component: () => import('../views/admin/VehicleAssetPage.vue'),
        meta: { requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'borrow',
        name: 'AssetBorrowRecord',
        component: () => import('../views/admin/AssetBorrowRecordPage.vue'),
        meta: { requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'maintenance',
        name: 'MaintenanceRecord',
        component: () => import('../views/admin/MaintenanceRecordPage.vue'),
        meta: { requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'user',
        name: 'UserManagement',
        component: () => import('../views/admin/UserManagementPage.vue'),
        meta: { requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'report',
        name: 'AssetReport',
        component: () => import('../views/admin/AssetReportPage.vue'),
        meta: { requiresAuth: true, roles: ['admin'] }
      }
    ]
  },
  {
    path: '/user-asset',
    component: () => import('../views/user/UserAssetLayout.vue'),
    redirect: '/user-asset/fixed-apply',
    meta: { requiresAuth: true, roles: ['user'] },
    children: [
      {
        path: 'fixed-apply',
        name: 'UserFixedApply',
        component: () => import('../views/user/UserFixedApplyPage.vue'),
        meta: { requiresAuth: true, roles: ['user'] }
      },
      {
        path: 'vehicle-apply',
        name: 'UserVehicleApply',
        component: () => import('../views/user/UserVehicleApplyPage.vue'),
        meta: { requiresAuth: true, roles: ['user'] }
      },
      {
        path: 'apply-record',
        name: 'UserAssetApplyRecord',
        component: () => import('../views/user/UserAssetApplyRecordPage.vue'),
        meta: { requiresAuth: true, roles: ['user'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 全局前置守卫
router.beforeEach((to, from, next) => {
  const userStr = localStorage.getItem('user')
  const user = userStr ? JSON.parse(userStr) : null
  const requiresAuth = to.meta && to.meta.requiresAuth
  const roles = to.meta && to.meta.roles

  // 检查是否需要认证
  if (requiresAuth && !user) {
    return next('/login')
  }
  // 检查用户角色是否有权限访问该路由
  if (roles && user && !roles.includes(user.role)) {
    if (user.role === 'admin') {
      return next('/asset')
    }
    if (user.role === 'user') {
      return next('/user-asset')
    }
    return next('/login')
  }

  next()
})

export default router
