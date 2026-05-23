import { createRouter, createWebHistory } from 'vue-router'

import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import OperatorHome from '../views/operator/OperatorHome.vue'
import ApproverHome from '../views/approver/ApproverHome.vue'
import MonitorHome from '../views/monitor/MonitorHome.vue'
import AdminHome from '../views/admin/AdminHome.vue'
import { clearAuthState, getRoleHomePath, getStoredAuth } from '../utils/auth'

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
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const { token, role } = getStoredAuth()
  const publicPaths = ['/login', '/register']

  if (to.path === '/') {
    next('/login')
    return
  }

  if (publicPaths.includes(to.path)) {
    next()
    return
  }

  if (to.meta.requiresAuth && (!token || !role)) {
    clearAuthState()
    next('/login')
    return
  }

  if (to.meta.requiresAuth && role && to.meta.role && to.meta.role !== role) {
    next(getRoleHomePath(role))
    return
  }

  next()
})

export default router
