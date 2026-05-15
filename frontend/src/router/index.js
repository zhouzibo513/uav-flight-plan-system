import { createRouter, createWebHistory } from 'vue-router'

import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import OperatorHome from '../views/operator/OperatorHome.vue'
import ApproverHome from '../views/approver/ApproverHome.vue'
import MonitorHome from '../views/monitor/MonitorHome.vue'
import AdminHome from '../views/admin/AdminHome.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { requiresAuth: false }
  },
  {
    path: '/operator/home',
    name: 'OperatorHome',
    component: OperatorHome,
    meta: { requiresAuth: true, role: 'operator' }
  },
  {
    path: '/approver/home',
    name: 'ApproverHome',
    component: ApproverHome,
    meta: { requiresAuth: true, role: 'approver' }
  },
  {
    path: '/monitor/home',
    name: 'MonitorHome',
    component: MonitorHome,
    meta: { requiresAuth: true, role: 'monitor' }
  },
  {
    path: '/admin/home',
    name: 'AdminHome',
    component: AdminHome,
    meta: { requiresAuth: true, role: 'admin' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：模拟登录状态检查
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('uav_token')
  const role = localStorage.getItem('uav_role')

  if (to.meta.requiresAuth) {
    if (!token || !role) {
      // 未登录，跳转到登录页
      next({ path: '/login', query: { redirect: to.fullPath } })
    } else if (to.meta.role && role !== to.meta.role && role !== 'admin') {
      // 角色不匹配（管理员可访问所有），重定向到其对应首页
      next(`/${role}/home`)
    } else {
      next()
    }
  } else {
    // 已登录用户访问登录/注册页，重定向到其首页
    if (token && (to.path === '/login' || to.path === '/register')) {
      next(`/${role}/home`)
    } else {
      next()
    }
  }
})

export default router
