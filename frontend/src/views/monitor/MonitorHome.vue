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
          <el-popover placement="bottom" width="300" trigger="click">
            <template #reference>
              <el-badge is-dot class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><Bell /></el-icon>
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
          @view-all-alerts="activeMenu = 'alerts'"
          @enter-monitor="activeMenu = 'realtime'"
          @select-task="handleSelectTask"
        />

        <!-- 实时监控 -->
        <RealTimeMonitor
          v-show="activeMenu === 'realtime'"
          ref="realTimeMonitorRef"
          v-model:selected-task-id="selectedTaskId"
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
          @upload-avatar="handleUploadAvatar"
        />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Odometer, VideoCamera, BellFilled, User, SwitchButton, 
  Promotion, Bell, WarningFilled, Clock
} from '@element-plus/icons-vue'

import MonitorDashboard from './components/MonitorDashboard.vue'
import RealTimeMonitor from './components/RealTimeMonitor.vue'
import AlertRecordCenter from './components/AlertRecordCenter.vue'
import MonitorHistory from './components/MonitorHistory.vue'
import MonitorProfile from './components/MonitorProfile.vue'
import { clearAuthState } from '@/utils/auth'
import { getAvatar, uploadAvatar } from '@/api/avatar'
import { logout } from '@/api/auth'

const router = useRouter()
const defaultAvatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const realTimeMonitorRef = ref(null)
const alertRecordRef = ref(null)

const activeMenu = ref('dashboard')
const selectedTaskId = ref(null)

const menuTitles = {
  dashboard: '工作台',
  realtime: '实时监控',
  alerts: '告警记录',
  history: '监控记录',
  profile: '个人中心'
}

const currentTitle = computed(() => menuTitles[activeMenu.value] || '工作台')

// 统计数据
const dashboardStats = ref([
  { title: '执行中任务', value: 6, icon: 'VideoCamera', color: '#3b82f6', desc: '当前正在执行的任务数' },
  { title: '今日告警', value: 3, icon: 'BellFilled', color: '#ef4444', desc: '今日产生的告警总数' },
  { title: '在线无人机', value: 8, icon: 'Promotion', color: '#10b981', desc: '当前在线的无人机' },
  { title: '累计监控时长', value: '156h', icon: 'Clock', color: '#f59e0b', desc: '本月累计监控时长' }
])

// 今日统计摘要
const todaySummary = ref({
  completedTasks: 12,
  totalFlightTime: '8.5h',
  avgFlightHeight: '125m',
  alertRate: '2.3%'
})

// 活跃任务列表
const activeTasks = ref([
  { 
    planId: 1, 
    planNo: 'FP202405001', 
    planName: '电力巡检-江宁线', 
    uavCode: 'UAV-001', 
    uavModel: 'M350 RTK',
    pilot: '张飞手',
    startTime: '2024-05-19 09:00:00',
    flightHeight: 120,
    status: 'executing',
    progress: 65,
    currentLocation: '南京市江宁区'
  },
  { 
    planId: 2, 
    planNo: 'FP202405002', 
    planName: '航拍测绘-滨湖区', 
    uavCode: 'UAV-003', 
    uavModel: 'Mavic 3E',
    pilot: '李小明',
    startTime: '2024-05-19 10:30:00',
    flightHeight: 80,
    status: 'executing',
    progress: 40,
    currentLocation: '无锡市滨湖区'
  },
  { 
    planId: 3, 
    planNo: 'FP202405003', 
    planName: '物流配送-园区线', 
    uavCode: 'UAV-005', 
    uavModel: 'FlyCart 30',
    pilot: '王大力',
    startTime: '2024-05-19 11:00:00',
    flightHeight: 50,
    status: 'executing',
    progress: 25,
    currentLocation: '苏州市工业园区'
  }
])

// 最近告警
const recentAlerts = ref([
  { id: 1, title: '无人机UAV-001电量低于20%', type: 'low_battery', time: '2024-05-19 14:32:00', isRead: false, planId: 1, uavCode: 'UAV-001' },
  { id: 2, title: '无人机UAV-003信号弱，可能影响监控', type: 'signal_weak', time: '2024-05-19 14:15:00', isRead: false, planId: 2, uavCode: 'UAV-003' },
  { id: 3, title: '无人机UAV-005超出规划区域', type: 'out_of_area', time: '2024-05-19 13:50:00', isRead: true, planId: 3, uavCode: 'UAV-005' }
])

// 未读告警数量
const unreadAlertCount = computed(() => {
  return recentAlerts.value.filter(a => !a.isRead).length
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
    planId: alert.planId,
    uavCode: alert.uavCode
  })
  if (recentAlerts.value.length > 20) {
    recentAlerts.value = recentAlerts.value.slice(0, 20)
  }
  ElMessage.warning(alert.title)
}

// 更新告警数量
const updateAlertCount = () => {}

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

onMounted(() => {
  loadAvatar()
})
</script>

<style>
/* 所有公共样式已移至 dashboard-components.css */
/* 此文件仅保留特定角色的自定义样式（如果有） */
</style>
