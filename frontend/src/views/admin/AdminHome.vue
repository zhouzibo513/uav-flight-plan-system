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
        <el-menu-item index="noFlyZone">
          <el-icon><MapLocation /></el-icon>
          <span>禁飞区管理</span>
        </el-menu-item>
        <el-menu-item index="logs">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="message">
          <el-icon><ChatDotSquare /></el-icon>
          <span>消息通知</span>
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
              <el-badge :value="unreadNoticeCount" :hidden="unreadNoticeCount === 0" class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><bell /></el-icon>
              </el-badge>
            </template>
            <div class="notification-content">
              <h4>消息通知</h4>
              <el-empty v-if="recentNotices.length === 0" description="暂无新消息" :image-size="60" />
              <div v-else class="notice-list">
                <div
                  v-for="notice in recentNotices"
                  :key="notice.notifId"
                  class="notice-item"
                  :class="{ unread: notice.isRead === 0 }"
                  @click="readNotification(notice)"
                >
                  <div class="notice-title">{{ notice.title }}</div>
                  <div class="notice-desc">{{ notice.content }}</div>
                  <div class="notice-time">{{ notice.createTime }}</div>
                </div>
              </div>
            </div>
          </el-popover>
          <el-dropdown @command="handleDropdownCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="profile.avatarUrl || defaultAvatarUrl" />
              <span class="username">{{ profile.realName || '管理员' }}</span>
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
          @backup="handleBackup"
          @clear-cache="handleClearCache"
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

        <!-- 禁飞区管理 -->
        <NoFlyZoneManagement
          v-show="activeMenu === 'noFlyZone'"
          ref="noFlyZoneRef"
        />

        <!-- 操作日志 -->
        <OperationLog
          v-show="activeMenu === 'logs'"
          ref="operationLogRef"
        />

        <!-- 消息通知 -->
        <MessageNotification
          v-show="activeMenu === 'message'"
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
          :stats="profileStats"
          @update-profile="handleUpdateProfile"
          @change-password="handleChangePassword"
          @upload-avatar="handleUploadAvatar"
        />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Odometer, UserFilled, Lock, Document, Setting, SwitchButton,
  Promotion, Bell, TrendCharts, Monitor, User, Warning, CircleCheck,
  ChatDotSquare, MapLocation
} from '@element-plus/icons-vue'

import AdminDashboard from './components/AdminDashboard.vue'
import UserManagement from './components/UserManagement.vue'
import RoleManagement from './components/RoleManagement.vue'
import NoFlyZoneManagement from './components/NoFlyZoneManagement.vue'
import OperationLog from './components/OperationLog.vue'
import SystemConfig from './components/SystemConfig.vue'
import MessageNotification from './components/MessageNotification.vue'
import AdminProfile from './components/AdminProfile.vue'
import { clearAuthState } from '@/utils/auth'
import { getAvatar, uploadAvatar } from '@/api/avatar'
import { logout, changePassword } from '@/api/auth'
import { getUserById, updateMyProfile } from '@/api/user'
import {
  getAdminDashboardStats, getSystemStatus, getOperationLogList,
  backupData, clearSystemCache
} from '@/api/admin'
import { getMyNotifications, getUnreadCount, markNotificationRead } from '@/api/notification'

const router = useRouter()
const activeMenu = ref('dashboard')
const defaultAvatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const userManagementRef = ref(null)
const roleManagementRef = ref(null)
const noFlyZoneRef = ref(null)
const operationLogRef = ref(null)
const systemConfigRef = ref(null)

const menuTitles = {
  dashboard: '系统概览',
  users: '用户管理',
  roles: '角色权限',
  noFlyZone: '禁飞区管理',
  logs: '操作日志',
  message: '消息通知',
  config: '系统设置',
  profile: '个人中心'
}

const currentTitle = computed(() => menuTitles[activeMenu.value] || '系统概览')

// 统计数据
const dashboardStats = ref([])
const rawDashboardData = ref(null)

// 个人中心统计数据（从仪表盘 API 获取）
const profileStats = computed(() => {
  const d = rawDashboardData.value
  if (!d) {
    return { adminDuration: 0, operationCount: 0, userCount: 0, roleCount: 4, systemScore: 98 }
  }
  return {
    adminDuration: d.adminDuration ?? 0,
    operationCount: d.operationCount ?? 0,
    userCount: d.totalUsers ?? 0,
    roleCount: d.roleCount ?? 4,
    systemScore: d.systemScore ?? 98
  }
})

// 系统状态
const systemStatus = ref({})

// 最近操作记录
const recentOperations = ref([])

// 消息通知
const unreadNoticeCount = ref(0)
const recentNotices = ref([])
let notificationSource = null
let notificationReconnectTimer = null

async function loadNotifications() {
  try {
    const result = await getMyNotifications({ pageNum: 1, pageSize: 5 })
    recentNotices.value = result?.records || []
    const unread = await getUnreadCount()
    unreadNoticeCount.value = unread?.unreadCount || 0
  } catch {
    // ignore
  }
}

function connectNotifications() {
  const token = localStorage.getItem('uav_token')
  if (!token) return
  if (notificationSource) {
    notificationSource.close()
    notificationSource = null
  }
  notificationSource = new EventSource(`/api/notifications/stream?token=${encodeURIComponent(token)}`)
  notificationSource.addEventListener('notification', () => {
    loadNotifications()
  })
  notificationSource.onerror = () => {
    notificationSource?.close()
    notificationSource = null
    if (notificationReconnectTimer) clearTimeout(notificationReconnectTimer)
    notificationReconnectTimer = setTimeout(connectNotifications, 5000)
  }
}

async function readNotification(item) {
  if (item?.notifId && item.isRead === 0) {
    await markNotificationRead(item.notifId)
    await loadNotifications()
  }
}

// 个人资料
const profile = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  department: '',
  role: '管理员',
  avatarUrl: ''
})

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

// 加载仪表盘数据
const loadDashboard = async () => {
  try {
    const data = await getAdminDashboardStats()
    rawDashboardData.value = data
    dashboardStats.value = [
      { title: '总用户数', value: data.totalUsers ?? 0, icon: 'UserFilled', color: '#3b82f6', desc: '系统注册用户总数' },
      { title: '今日活跃', value: data.todayActive ?? 0, icon: 'Monitor', color: '#10b981', desc: '今日访问用户数' },
      { title: '系统告警', value: data.systemAlerts ?? 0, icon: 'Bell', color: '#ef4444', desc: '未处理的系统告警' },
      { title: '累计计划', value: data.totalPlans ?? 0, icon: 'TrendCharts', color: '#f59e0b', desc: '历史飞行计划总数' }
    ]
  } catch (e) {
    console.error('加载仪表盘数据失败:', e)
    rawDashboardData.value = null
    dashboardStats.value = [
      { title: '总用户数', value: 0, icon: 'UserFilled', color: '#3b82f6', desc: '系统注册用户总数' },
      { title: '今日活跃', value: 0, icon: 'Monitor', color: '#10b981', desc: '今日访问用户数' },
      { title: '系统告警', value: 0, icon: 'Bell', color: '#ef4444', desc: '未处理的系统告警' },
      { title: '累计计划', value: 0, icon: 'TrendCharts', color: '#f59e0b', desc: '历史飞行计划总数' }
    ]
  }
}

// 加载系统状态
const loadSystemStatus = async () => {
  try {
    const data = await getSystemStatus()
    systemStatus.value = {
      serverStatus: data.serverStatus || '未知',
      dbStatus: data.dbConnection || '未知',
      redisStatus: data.redisStatus || '未知',
      appVersion: data.currentVersion || 'v1.0.0',
      lastBackup: data.lastBackup || '暂无',
      uptime: data.uptime || '未知',
      cpuUsage: data.cpuUsage || '--',
      memoryUsage: data.memoryUsage || '--'
    }
  } catch (e) {
    console.error('加载系统状态失败:', e)
    systemStatus.value = {
      serverStatus: '未知',
      dbStatus: '未知',
      redisStatus: '未知',
      appVersion: 'v1.0.0',
      lastBackup: '暂无',
      uptime: '未知',
      cpuUsage: '--',
      memoryUsage: '--'
    }
  }
}

// 加载操作日志
const loadRecentOperations = async () => {
  try {
    const data = await getOperationLogList({ pageNum: 1, pageSize: 5 })
    if (data?.records) {
      recentOperations.value = data.records.map(log => ({
        id: log.logId,
        user: log.username,
        action: log.operation,
        time: log.createTime,
        ip: log.ip
      }))
    }
  } catch (e) {
    console.error('加载操作日志失败:', e)
    recentOperations.value = []
  }
}

// 配置更新
const handleConfigUpdated = () => {
  ElMessage.success('系统配置已更新')
}

// 备份
const handleBackup = async () => {
  ElMessageBox.confirm('确定要立即备份数据吗？', '确认备份', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await backupData()
      ElMessage.success('数据备份完成')
      loadSystemStatus()
    } catch (e) {
      ElMessage.error(e.message || '数据备份失败')
    }
  })
}

// 清理缓存
const handleClearCache = async () => {
  try {
    await clearSystemCache()
    ElMessage.success('缓存清理完成')
  } catch (e) {
    ElMessage.error(e.message || '缓存清理失败')
  }
}

// 修改密码
const handleChangePassword = async (data) => {
  try {
    await changePassword({
      oldPassword: data.oldPassword,
      newPassword: data.newPassword,
      confirmPassword: data.confirmPassword
    })
    ElMessage.success('密码修改成功')
  } catch (e) {
    ElMessage.error(e.message || '密码修改失败')
  }
}

// 更新个人资料
const handleUpdateProfile = async (data) => {
  try {
    await updateMyProfile({
      realName: data.realName,
      phone: data.phone,
      email: data.email
    })
    Object.assign(profile, data)
    ElMessage.success('个人资料更新成功')
  } catch (e) {
    ElMessage.error(e.message || '更新失败')
  }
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

// 加载用户信息
const loadUserProfile = async () => {
  const userId = getCurrentUserId()
  if (!userId) return

  try {
    const user = await getUserById(userId)
    profile.username = user.username || ''
    profile.realName = user.realName || ''
    profile.phone = user.phone || ''
    profile.email = user.email || ''
    profile.role = user.roleCode === 'ADMIN' ? '管理员' : (user.roleName || '')
  } catch (e) {
    console.error('加载用户信息失败:', e)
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

onMounted(() => {
  loadDashboard()
  loadSystemStatus()
  loadRecentOperations()
  loadAvatar()
  loadUserProfile()
  loadNotifications()
  connectNotifications()

  window.addEventListener('admin-menu-change', (event) => {
    if (event.detail && event.detail.index) {
      activeMenu.value = event.detail.index
    }
  })
})

onBeforeUnmount(() => {
  if (notificationReconnectTimer) clearTimeout(notificationReconnectTimer)
  notificationSource?.close()
  notificationSource = null
})

onUnmounted(() => {
  window.removeEventListener('admin-menu-change', () => {})
})
</script>

<style>
/* 所有公共样式已移至 dashboard-components.css */
/* 此文件仅保留特定角色的自定义样式（如果有） */
</style>
