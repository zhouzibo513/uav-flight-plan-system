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
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="flight-manage">
          <el-icon><Promotion /></el-icon>
          <span>飞行管理</span>
        </el-menu-item>
        <el-menu-item index="realtime">
          <el-icon><VideoCamera /></el-icon>
          <span>实时监控</span>
        </el-menu-item>
        <el-menu-item index="alerts">
          <el-icon><BellFilled /></el-icon>
          <span>告警记录</span>
        </el-menu-item>
        <el-menu-item index="history">
          <el-icon><Clock /></el-icon>
          <span>监控记录</span>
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
          <el-popover placement="bottom" width="320" trigger="click">
            <template #reference>
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><Bell /></el-icon>
              </el-badge>
            </template>
            <div class="notification-content">
              <h4>消息通知</h4>
              <el-empty v-if="notifications.length === 0" description="暂无新消息" :image-size="60" />
              <div v-else class="notice-list">
                <div
                  v-for="n in notifications.slice(0, 5)"
                  :key="n.notifId"
                  class="notice-item"
                  :class="{ unread: n.isRead === 0 }"
                  @click="readNotification(n)"
                >
                  <div class="notice-title">{{ n.title }}</div>
                  <div class="notice-desc">{{ n.content }}</div>
                  <div class="notice-time">{{ n.createTime }}</div>
                </div>
              </div>
            </div>
          </el-popover>
          <el-dropdown @command="handleDropdownCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="profile.avatarUrl || defaultAvatarUrl" />
              <span class="username">监控人员</span>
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
        <!-- 工作台 -->
        <MonitorDashboard
          v-show="activeMenu === 'dashboard'"
          :stats="dashboardStats"
          :active-tasks="activeTasks"
          :recent-alerts="recentAlerts"
          :today-summary="todaySummary"
          :alert-stats="alertStats"
          @view-all-alerts="activeMenu = 'alerts'"
          @enter-monitor="activeMenu = 'realtime'"
          @select-task="handleSelectTask"
        />

        <!-- 飞行管理 -->
        <FlightManagePage
          v-show="activeMenu === 'flight-manage'"
        />

        <!-- 实时监控 -->
        <RealTimeMonitor
          v-show="activeMenu === 'realtime'"
          ref="realTimeMonitorRef"
          @alert-triggered="handleAlertTriggered"
        />

        <!-- 告警记录 -->
        <AlertRecordCenter
          v-show="activeMenu === 'alerts'"
          ref="alertRecordRef"
          @alert-count-update="updateAlertCount"
        />

        <!-- 监控记录 -->
        <MonitorHistory
          v-show="activeMenu === 'history'"
        />

        <!-- 个人中心 -->
        <MonitorProfile
          v-show="activeMenu === 'profile'"
          :profile="profile"
          @update-profile="handleUpdateProfile"
          @change-password="handleChangePassword"
          @upload-avatar="handleUploadAvatar"
        />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Odometer, VideoCamera, BellFilled, User, SwitchButton,
  Promotion, Bell, WarningFilled, Clock
} from '@element-plus/icons-vue'

import MonitorDashboard from './components/MonitorDashboard.vue'
import FlightManagePage from './components/FlightManagePage.vue'
import RealTimeMonitor from './components/RealTimeMonitor.vue'
import AlertRecordCenter from './components/AlertRecordCenter.vue'
import MonitorHistory from './components/MonitorHistory.vue'
import MonitorProfile from './components/MonitorProfile.vue'
import { clearAuthState } from '@/utils/auth'
import { getAvatar, uploadAvatar } from '@/api/avatar'
import { logout, changePassword } from '@/api/auth'
import { getActiveFlights, getAlertStats, getAlerts, getUavCount, getCompletedPlans } from '@/api/monitor'
import { getUserById, updateMyProfile } from '@/api/user'
import { getMyNotifications, getUnreadCount, markNotificationRead } from '@/api/notification'

const router = useRouter()
const defaultAvatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const realTimeMonitorRef = ref(null)
const alertRecordRef = ref(null)

const activeMenu = ref('dashboard')
const selectedTaskId = ref(null)

const menuTitles = {
  dashboard: '工作台',
  'flight-manage': '飞行管理',
  realtime: '实时监控',
  alerts: '告警记录',
  history: '监控记录',
  profile: '个人中心'
}

const currentTitle = computed(() => menuTitles[activeMenu.value] || '工作台')

// 消息通知
const notifications = ref([])
const unreadCount = ref(0)
let notificationSource = null
let notificationReconnectTimer = null

async function loadNotifications() {
  try {
    const result = await getMyNotifications({ pageNum: 1, pageSize: 10 })
    notifications.value = result?.records || []
    const unread = await getUnreadCount()
    unreadCount.value = unread?.unreadCount || 0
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

// 统计数据（真实 API）
const dashboardStats = ref([
  { title: '执行中任务', value: 0, icon: 'VideoCamera', color: '#3b82f6', desc: '当前正在执行的任务数' },
  { title: '待处理告警', value: 0, icon: 'BellFilled', color: '#ef4444', desc: '待处理告警总数' },
  { title: '无人机总数', value: 0, icon: 'Promotion', color: '#10b981', desc: '系统中已注册的无人机' },
  { title: '系统时间', value: '', icon: 'Clock', color: '#f59e0b', desc: '当前系统时间' }
])

// 今日统计摘要
const todaySummary = ref({
  completedTasks: 0,
  avgFlightHeight: '--m',
  alertRate: '0%'
})

// 活跃任务列表
const activeTasks = ref([])

// 最近告警
const recentAlerts = ref([])

// 告警统计数据（总/未处理/已确认/已解决）
const alertStats = ref({ total: 0, pending: 0, confirmed: 0, resolved: 0 })

// 未读告警数量
const unreadAlertCount = computed(() => {
  return recentAlerts.value.filter(a => a.handleStatus === 0).length
})

// 告警类型映射 (后端 int → 前端字符串)
const mapAlertType = (type) => {
  const map = { 1: 'out_of_area', 2: 'over_height', 3: 'low_battery', 4: 'signal_weak', 5: 'abnormal' }
  return map[type] || 'abnormal'
}

// 加载仪表盘数据
const loadDashboardData = async () => {
  try {
    const [flights, alertsResult, uavCountResult, completed] = await Promise.all([
      getActiveFlights().catch(() => []),
      getAlerts({ pageNum: 1, pageSize: 5, handleStatus: 0 }).catch(() => ({ records: [] })),
      getUavCount().catch(() => ({ count: 0 })),
      getCompletedPlans().catch(() => [])
    ])

    // 告警统计
    const statsData = await getAlertStats().catch(() => ({}))
    alertStats.value = {
      total: statsData.total || 0,
      pending: statsData.pending || 0,
      confirmed: statsData.confirmed || 0,
      resolved: statsData.resolved || 0
    }

    dashboardStats.value[0].value = flights?.length || 0
    dashboardStats.value[1].value = alertStats.value.pending
    dashboardStats.value[2].value = uavCountResult?.count || 0

    const now = new Date()
    dashboardStats.value[3].value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })

    // 活跃任务列表
    activeTasks.value = (flights || []).map(f => ({
      ...f,
      battery: f.battery != null ? f.battery : '--',
      flightHeight: f.flightHeight != null ? f.flightHeight : '--'
    }))

    // 计算平均飞行高度（今日：已完成 + 飞行中）
    const allHeights = []
    if (completed?.length) completed.forEach(p => { if (p.flightHeight) allHeights.push(Number(p.flightHeight)) })
    if (flights?.length) flights.forEach(f => { if (f.flightHeight) allHeights.push(Number(f.flightHeight)) })
    if (allHeights.length > 0) {
      const avg = allHeights.reduce((a, b) => a + b, 0) / allHeights.length
      todaySummary.value.avgFlightHeight = Math.round(avg) + 'm'
    } else {
      todaySummary.value.avgFlightHeight = '--m'
    }

    // 最近告警
    recentAlerts.value = (alertsResult?.records || []).map(a => ({
      id: a.alertId,
      title: a.alertDetail || '告警',
      type: mapAlertType(a.alertType),
      time: a.triggerTime,
      isRead: a.handleStatus !== 0,
      handleStatus: a.handleStatus,
      planId: a.planId,
      uavCode: a.uavCode
    }))

    todaySummary.value.completedTasks = completed?.length || 0

    // 今日告警率 = 今日告警数 / 今日飞行计划数
    const today = new Date().toISOString().split('T')[0]
    const todayAlerts = await getAlerts({
      pageNum: 1, pageSize: 1,
      startTime: today + ' 00:00:00',
      endTime: today + ' 23:59:59'
    }).catch(() => ({ total: 0 }))
    const totalPlansToday = (completed?.length || 0) + (flights?.length || 0)
    if (totalPlansToday > 0 && todayAlerts?.total > 0) {
      todaySummary.value.alertRate = (todayAlerts.total / totalPlansToday * 100).toFixed(1) + '%'
    } else if (totalPlansToday > 0) {
      todaySummary.value.alertRate = '0%'
    } else {
      todaySummary.value.alertRate = '--'
    }
  } catch (e) {
    console.error('加载仪表盘数据失败:', e)
  }
}

// 刷新时间
let timeTimer = null
const startTimeTick = () => {
  timeTimer = setInterval(() => {
    const now = new Date()
    dashboardStats.value[3].value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }, 30000) // 每 30 秒刷新
}

// 切换到工作台时刷新数据
watch(activeMenu, (val) => {
  if (val === 'dashboard') loadDashboardData()
})

// 个人资料
const profile = reactive({
  username: 'monitor',
  realName: '无人机监控人员',
  phone: '13812345678',
  email: 'monitor@uav.com',
  department: '飞行监控部',
  role: '监控人员',
  avatarUrl: ''
})

// 获取告警类型样式
const getAlertTypeClass = (type) => {
  const types = {
    low_battery: 'alert-battery',
    signal_weak: 'alert-signal',
    out_of_area: 'alert-area',
    abnormal: 'alert-abnormal'
  }
  return types[type] || 'alert-default'
}

// 处理菜单选择
const handleMenuSelect = (index) => {
  activeMenu.value = index
}

// 处理选择任务
const handleSelectTask = (task) => {
  selectedTaskId.value = task.planId
  activeMenu.value = 'realtime'
}

// 处理告警触发
const handleAlertTriggered = (alert) => {
  recentAlerts.value.unshift({
    id: Date.now(),
    title: alert.title,
    type: alert.type,
    time: new Date().toLocaleString(),
    isRead: false,
    handleStatus: 0,
    planId: alert.planId,
    uavCode: alert.uavCode
  })
  if (recentAlerts.value.length > 20) {
    recentAlerts.value = recentAlerts.value.slice(0, 20)
  }
  ElMessage.warning(alert.title)
}

// 更新告警数量
const updateAlertCount = (count) => {
  dashboardStats.value[1].value = count || 0
}

// 前往告警页面
const goToAlerts = () => {
  activeMenu.value = 'alerts'
}

// 处理下拉命令
const handleDropdownCommand = (command) => {
  if (command === 'profile') {
    activeMenu.value = 'profile'
  } else if (command === 'logout') {
    handleLogout()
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
    profile.role = '监控人员'
  } catch (e) {
    console.error('加载用户信息失败:', e)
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

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try { await logout() } catch (e) { console.warn('logout API failed', e) }
    clearAuthState()
    ElMessage.success('已退出登录')
    router.push('/login')
  })
}

onMounted(() => {
  loadAvatar()
  loadUserProfile()
  loadDashboardData()
  startTimeTick()
  loadNotifications()
  connectNotifications()
})

onBeforeUnmount(() => {
  if (notificationReconnectTimer) clearTimeout(notificationReconnectTimer)
  notificationSource?.close()
  notificationSource = null
})
</script>

<style>
/* 所有公共样式已移至 dashboard-components.css */
/* 此文件仅保留特定角色的自定义样式（如果有） */
</style>
