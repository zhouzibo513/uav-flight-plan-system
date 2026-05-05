import { createRouter, createWebHistory } from 'vue-router'

import OperatorHome from '../views/operator/OperatorHome.vue'
import ApproverHome from '../views/approver/ApproverHome.vue'

//需要把监控人员和管理的页面替换成实际路径 不然点进去是空白的
const MonitorHome = {
  template: '<div class="role-placeholder"><h1>监控人员界面</h1></div>'
}

const AdminHome = {
  template: '<div class="role-placeholder"><h1>管理员界面</h1></div>'
}

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login'
  },
  {
    path: '/operator/home',
    name: 'OperatorHome',
    component: OperatorHome
  },
  {
    path: '/approver/home',
    name: 'ApproverHome',
    component: ApproverHome
  },
  {
    path: '/monitor/home',
    name: 'MonitorHome',
    component: MonitorHome
  },
  {
    path: '/admin/home',
    name: 'AdminHome',
    component: AdminHome
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router