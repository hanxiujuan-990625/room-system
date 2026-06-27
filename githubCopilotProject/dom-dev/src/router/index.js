import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: 'ログイン', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: 'ダッシュボード', icon: 'Odometer' }
      },
      // 基礎情報管理
      {
        path: 'dormitory',
        name: 'Dormitory',
        component: () => import('@/views/dormitory/index.vue'),
        meta: { title: '寮情報管理', icon: 'HomeFilled' }
      },
      {
        path: 'room',
        name: 'Room',
        component: () => import('@/views/room/index.vue'),
        meta: { title: '部屋情報管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'resident',
        name: 'Resident',
        component: () => import('@/views/resident/index.vue'),
        meta: { title: '入居者情報', icon: 'UserFilled' }
      },
      // 入退寮管理
      {
        path: 'occupancy',
        name: 'Occupancy',
        component: () => import('@/views/occupancy/index.vue'),
        meta: { title: '入退寮管理', icon: 'SwitchFilled' }
      },
      // 寮費管理
      {
        path: 'billing',
        name: 'Billing',
        component: () => import('@/views/billing/index.vue'),
        meta: { title: '寮費管理', icon: 'Money' }
      },
      {
        path: 'fee-rules',
        name: 'FeeRules',
        component: () => import('@/views/billing/FeeRules.vue'),
        meta: { title: '費用規則管理', icon: 'Setting' }
      },
      // データインポート
      {
        path: 'imports',
        name: 'Imports',
        component: () => import('@/views/imports/index.vue'),
        meta: { title: 'データインポート', icon: 'Upload' }
      },
      // システム管理
      {
        path: 'system/users',
        name: 'SystemUsers',
        component: () => import('@/views/system/users.vue'),
        meta: { title: 'ユーザー管理', icon: 'User' }
      },
      {
        path: 'system/roles',
        name: 'SystemRoles',
        component: () => import('@/views/system/roles.vue'),
        meta: { title: 'ロール権限管理', icon: 'Key' }
      },
      {
        path: 'system/audit-logs',
        name: 'SystemAuditLogs',
        component: () => import('@/views/system/auditLogs.vue'),
        meta: { title: '操作ログ', icon: 'Document' }
      },
      {
        path: 'system/settings',
        name: 'SystemSettings',
        component: () => import('@/views/system/settings.vue'),
        meta: { title: 'システム設定', icon: 'Tools' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 寮管理システム` : '寮管理システム'

  if (to.meta.noAuth) {
    next()
    return
  }

  const token = localStorage.getItem('access_token')
  if (!token) {
    next('/login')
    return
  }

  const authStore = useAuthStore()
  if (!authStore.user) {
    try {
      await authStore.fetchUserInfo()
    } catch (e) {
      localStorage.removeItem('access_token')
      localStorage.removeItem('refresh_token')
      next('/login')
      return
    }
  }
  next()
})

export default router
