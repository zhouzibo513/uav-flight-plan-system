<template>
  <el-container class="app-container">
    <!-- 侧边栏 -->
    <el-aside width="240px" class="app-aside">
      <div class="logo-area">
        <el-icon :size="32" color="#3b82f6"><Promotion /></el-icon>
        <div class="logo-text">
          <h3>无人机管理系统</h3>
          <p>UAV Flight Plan System</p>
        </div>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="side-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="dashboard">
          <el-icon><Odometer /></el-icon>
          <span>系统概览</span>
        </el-menu-item>
        <el-menu-item index="users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="roles">
          <el-icon><Lock /></el-icon>
          <span>角色权限</span>
        </el-menu-item>
        <el-menu-item index="logs">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="settings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
        <el-menu-item index="profile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>

      <div class="logout-area">
        <el-button type="danger" plain class="logout-btn" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </div>
    </el-aside>

    <!-- 主内容区 -->
    <el-container class="main-container">
      <el-header class="app-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-popover placement="bottom" width="300" trigger="click">
            <template #reference>
              <el-badge value="5" class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><Bell /></el-icon>
              </el-badge>
            </template>
            <div class="notification-content">
              <h4>系统通知</h4>
              <div class="msg-item">新用户注册申请待审核</div>
              <div class="msg-item">系统备份已完成</div>
              <div class="msg-item">服务器负载预警</div>
            </div>
          </el-popover>
          <el-dropdown @command="handleDropdownCommand">
            <span class="user-info">
              <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
              <span class="username">管理员</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="app-main">
        <!-- 仪表盘 -->
        <div v-if="activeMenu === 'dashboard'" class="content-box">
          <el-row :gutter="20">
            <el-col :span="6" v-for="item in stats" :key="item.title">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-icon" :style="{ background: item.color }">
                    <el-icon :size="24"><component :is="item.icon" /></el-icon>
                  </div>
                  <div class="stat-info">
                    <p class="stat-title">{{ item.title }}</p>
                    <h3 class="stat-value">{{ item.value }}</h3>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-card class="mt-20">
            <template #header>
              <div class="card-header">
                <span>系统运行状态</span>
                <el-tag type="success">正常</el-tag>
              </div>
            </template>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="服务器状态">运行中</el-descriptions-item>
              <el-descriptions-item label="数据库连接">已连接</el-descriptions-item>
              <el-descriptions-item label="Redis缓存">正常</el-descriptions-item>
              <el-descriptions-item label="当前版本">v1.0.0</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </div>

        <!-- 其他页面占位 -->
        <el-card v-else class="content-box">
          <el-empty :description="`这里是 ${currentTitle} 页面`" />
        </el-card>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Odometer, UserFilled, Lock, Document, Setting, SwitchButton, 
  Promotion, Bell, TrendCharts, Monitor, User
} from '@element-plus/icons-vue'

const router = useRouter()
const activeMenu = ref('dashboard')

const menuTitles = {
  dashboard: '系统概览',
  users: '用户管理',
  roles: '角色权限',
  logs: '操作日志',
  settings: '系统设置',
  profile: '个人中心'
}

const currentTitle = computed(() => menuTitles[activeMenu.value])

const stats = [
  { title: '总用户数', value: 42, icon: UserFilled, color: '#3b82f6' },
  { title: '今日活跃', value: 18, icon: Monitor, color: '#10b981' },
  { title: '系统告警', value: 1, icon: Bell, color: '#ef4444' },
  { title: '累计计划', value: 1256, icon: TrendCharts, color: '#f59e0b' }
]

const handleMenuSelect = (index) => {
  activeMenu.value = index
}

const handleDropdownCommand = (command) => {
  if (command === 'profile') {
    activeMenu.value = 'profile'
  } else if (command === 'logout') {
    handleLogout()
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('uav_token')
    localStorage.removeItem('uav_role')
    ElMessage.success('已退出登录')
    router.push('/login')
  })
}
</script>

<style>
/* 不使用 scoped，让全局样式生效 */
.app-container {
  height: 100vh;
}

.app-aside {
  background-color: #ffffff;
  border-right: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
}

.logo-area {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid #f1f5f9;
  gap: 12px;
}

.logo-text h3 {
  margin: 0;
  font-size: 14px;
  color: #0f172a;
}

.logo-text p {
  margin: 2px 0 0;
  font-size: 10px;
  color: #94a3b8;
}

.side-menu {
  border-right: none;
  flex: 1;
  padding: 10px 0;
}

.logout-area {
  padding: 16px;
  border-top: 1px solid #f1f5f9;
}

.logout-btn {
  width: 100%;
}

.main-container {
  background-color: #f8fafc;
}

.app-header {
  background-color: #ffffff;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
}

.app-main {
  padding: 24px;
}

.content-box {
  min-height: 100%;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-title {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}

.stat-value {
  margin: 4px 0 0;
  font-size: 24px;
  color: #0f172a;
}

.mt-20 {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
