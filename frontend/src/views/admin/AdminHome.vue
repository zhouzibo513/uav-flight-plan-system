<template>
  <el-container class="app-container">
    <!-- 侧边栏 -->
    <el-aside width="260px" class="app-aside">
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
        <el-menu-item index="config">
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
              <el-badge is-dot class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><bell /></el-icon>
              </el-badge>
            </template>
            <div class="notification-content">
              <h4>消息通知</h4>
              <el-empty description="暂无新消息" :image-size="60" />
            </div>
          </el-popover>
          <el-dropdown @command="handleDropdownCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="profile.avatarUrl || defaultAvatarUrl" />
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
        <!-- 系统概览 -->
        <AdminDashboard
          v-show="activeMenu === 'dashboard'"
          :stats="dashboardStats"
          :system-status="systemStatus"
          :recent-operations="recentOperations"
          @view-all-logs="activeMenu = 'logs'"
        />

        <!-- 用户管理 -->
        <UserManagement
          v-show="activeMenu === 'users'"
          ref="userManagementRef"
        />

        <!-- 角色权限 -->
        <RoleManagement
          v-show="activeMenu === 'roles'"
          ref="roleManagementRef"
        />

        <!-- 操作日志 -->
        <OperationLog
          v-show="activeMenu === 'logs'"
          ref="operationLogRef"
        />

        <!-- 系统设置 -->
        <SystemConfig
          v-show="activeMenu === 'config'"
          ref="systemConfigRef"
          @config-updated="handleConfigUpdated"
        />

        <!-- 个人中心 -->
        <AdminProfile
          v-show="activeMenu === 'profile'"
          :profile="profile"
          @update-profile="handleUpdateProfile"
          @upload-avatar="handleUploadAvatar"
        />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Odometer, UserFilled, Lock, Document, Setting, SwitchButton, 
  Promotion, Bell, TrendCharts, Monitor, User, Warning, CircleCheck
} from '@element-plus/icons-vue'

import AdminDashboard from './components/AdminDashboard.vue'
import UserManagement from './components/UserManagement.vue'
import RoleManagement from './components/RoleManagement.vue'
import OperationLog from './components/OperationLog.vue'
import SystemConfig from './components/SystemConfig.vue'
import AdminProfile from './components/AdminProfile.vue'
import { clearAuthState } from '@/utils/auth'
import { getAvatar, uploadAvatar } from '@/api/avatar'
import { logout } from '@/api/auth'

const router = useRouter()
const activeMenu = ref('dashboard')
const defaultAvatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const userManagementRef = ref(null)
const roleManagementRef = ref(null)
const operationLogRef = ref(null)
const systemConfigRef = ref(null)

const menuTitles = {
  dashboard: '系统概览',
  users: '用户管理',
  roles: '角色权限',
  logs: '操作日志',
  config: '系统设置',
  profile: '个人中心'
}

const currentTitle = computed(() => menuTitles[activeMenu.value] || '系统概览')

// 统计数据
const dashboardStats = ref([
  { title: '总用户数', value: 42, icon: 'UserFilled', color: '#3b82f6', desc: '系统注册用户总数' },
  { title: '今日活跃', value: 18, icon: 'Monitor', color: '#10b981', desc: '今日访问用户数' },
  { title: '系统告警', value: 1, icon: 'Bell', color: '#ef4444', desc: '未处理的系统告警' },
  { title: '累计计划', value: 1256, icon: 'TrendCharts', color: '#f59e0b', desc: '历史飞行计划总数' }
])

// 系统状态
const systemStatus = ref({
  serverStatus: '运行中',
  dbStatus: '已连接',
  redisStatus: '正常',
  appVersion: 'v1.0.0',
  lastBackup: '2024-05-19 02:00:00',
  uptime: '15天 6小时'
})

// 最近操作记录
const recentOperations = ref([
  { id: 1, user: 'admin', action: '新增用户 operator', time: '2024-05-19 10:30:00', ip: '192.168.1.1' },
  { id: 2, user: 'admin', action: '修改系统配置', time: '2024-05-19 09:15:00', ip: '192.168.1.1' },
  { id: 3, user: 'operator', action: '提交飞行计划', time: '2024-05-19 08:45:00', ip: '192.168.1.5' }
])

// 未读通知数量
const unreadNoticeCount = ref(2)

// 最近通知
const recentNotices = ref([
  { id: 1, title: '新用户注册申请待审核', type: 'user', icon: 'UserFilled', time: '2024-05-19 10:00:00', isRead: false },
  { id: 2, title: '系统备份已完成', type: 'success', icon: 'CircleCheck', time: '2024-05-19 02:05:00', isRead: false },
  { id: 3, title: '服务器负载预警', type: 'warning', icon: 'Warning', time: '2024-05-18 15:30:00', isRead: true }
])

// 个人资料
const profile = reactive({
  username: 'admin',
  realName: '系统管理员',
  phone: '13812345678',
  email: 'admin@uav.com',
  department: '系统管理部',
  role: '管理员',
  avatarUrl: ''
})

// 获取通知图标样式
const getNoticeIconClass = (type) => {
  const types = {
    user: 'notice-user',
    success: 'notice-success',
    warning: 'notice-warning'
  }
  return types[type] || 'notice-default'
}

// 处理菜单选择
const handleMenuSelect = (index) => {
  activeMenu.value = index
}

// 处理下拉命令
const handleDropdownCommand = (command) => {
  if (command === 'profile') {
    activeMenu.value = 'profile'
  } else if (command === 'logout') {
    handleLogout()
  }
}

// 前往通知页面
const goToNotices = () => {
  ElMessage.info('通知功能开发中')
}

// 配置更新
const handleConfigUpdated = () => {
  ElMessage.success('系统配置已更新')
}

// 更新个人资料
const handleUpdateProfile = (data) => {
  Object.assign(profile, data)
  ElMessage.success('个人资料更新成功')
}

const getCurrentUserId = () => {
  try {
    return JSON.parse(localStorage.getItem('uav_user') || '{}')?.userId
  } catch {
    return null
  }
}

const loadAvatar = async () => {
  const userId = getCurrentUserId()
  if (!userId) return

  try {
    const data = await getAvatar(userId)
    profile.avatarUrl = data?.avatarUrl || ''
  } catch (error) {
    console.error(error)
    profile.avatarUrl = ''
  }
}

const handleUploadAvatar = async (file) => {
  const userId = getCurrentUserId()
  if (!userId) {
    ElMessage.warning('当前用户信息缺少用户ID，无法上传头像')
    return
  }

  try {
    const data = await uploadAvatar(userId, file)
    profile.avatarUrl = data?.avatarUrl || ''
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '头像上传失败')
  }
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await logout()
    } catch (e) {
      console.warn('logout API failed', e)
    }
    clearAuthState()
    ElMessage.success('已退出登录')
    router.push('/login')
  })
}

// 监听 AdminDashboard 发出的菜单切换事件
onMounted(() => {
  loadAvatar()
  window.addEventListener('admin-menu-change', (event) => {
    if (event.detail && event.detail.index) {
      activeMenu.value = event.detail.index
    }
  })
})

onUnmounted(() => {
  window.removeEventListener('admin-menu-change', () => {})
})
</script>

<style>
/* 所有公共样式已移至 dashboard-components.css */
/* 此文件仅保留特定角色的自定义样式（如果有） */
</style>
