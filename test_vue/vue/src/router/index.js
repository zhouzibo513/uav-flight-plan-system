import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Home from '@/views/Home.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: Home,
      meta: { requiresAuth: true }, // 标记需要登录
    },
    {
      path: '/login',
      name: 'login',
      component: Login,
    },
    {
      path: '/register',
      name: 'register',
      component: Register,
    },
  ],
})

// 全局前置守卫
router.beforeEach((to, from) => {
  // 定义不需要登录就能访问的页面（白名单）
  const whiteList = ['/login', '/register']
  
  let hasToken = false
  try {
    const token = localStorage.getItem('token')
    hasToken = !!token
    console.log('当前路由:', to.path, '| Token状态:', hasToken)
  } catch (e) {
    console.warn('LocalStorage 访问受限，视为未登录')
  }

  if (hasToken) {
    // 已登录
    if (whiteList.includes(to.path)) {
      // 如果已登录还去登录/注册页，强制跳转到首页
      return '/'
    }
  } else {
    // 未登录
    if (!whiteList.includes(to.path)) {
      // 访问非白名单页面，重定向到登录页
      return '/login'
    }
  }
  // 默认放行
})

export default router
