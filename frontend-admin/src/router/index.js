import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore, UserRole } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer', requiredRole: UserRole.ADMIN }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'User', requiredRole: UserRole.SUPER_ADMIN }
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/index.vue'),
        meta: { title: '分类管理', icon: 'Menu', requiredRole: UserRole.ADMIN }
      },
      {
        path: 'dress',
        name: 'Dress',
        component: () => import('@/views/dress/index.vue'),
        meta: { title: '礼服管理', icon: 'Goods', requiredRole: UserRole.ADMIN }
      },
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/index.vue'),
        meta: { title: '订单管理', icon: 'List', requiredRole: UserRole.ADMIN }
      },
      {
        path: 'appointment',
        name: 'Appointment',
        component: () => import('@/views/appointment/index.vue'),
        meta: { title: '预约管理', icon: 'Calendar', requiredRole: UserRole.ADMIN }
      },
      {
        path: 'review',
        name: 'Review',
        component: () => import('@/views/review/index.vue'),
        meta: { title: '评价管理', icon: 'ChatDotRound', requiredRole: UserRole.ADMIN }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('@/views/log/index.vue'),
        meta: { title: '操作日志', icon: 'Document', requiredRole: UserRole.SUPER_ADMIN }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || '礼服订购系统'} - 管理后台`
  
  const userStore = useUserStore()
  const token = userStore.token
  
  if (to.path === '/login') {
    next()
    return
  }
  
  if (!token) {
    next('/login')
    return
  }
  
  const requiredRole = to.meta.requiredRole
  if (requiredRole !== undefined && userStore.role < requiredRole) {
    next('/dashboard')
    return
  }
  
  next()
})

export default router
