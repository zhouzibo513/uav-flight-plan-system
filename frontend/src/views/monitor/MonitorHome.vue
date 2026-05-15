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
        <el-menu-item index="monitoring">
          <el-icon><VideoCamera /></el-icon>
          <span>实时监控</span>
        </el-menu-item>
        <el-menu-item index="alerts">
          <el-icon><BellFilled /></el-icon>
          <span>告警记录</span>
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
              <el-badge value="3" class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><Bell /></el-icon>
              </el-badge>
            </template>
            <div class="notification-content">
              <h4>告警通知</h4>
              <div class="msg-item">无人机 UAV-001 偏离航线</div>
              <div class="msg-item">空域 B-02 临时管制</div>
              <div class="msg-item">电池电量低于 20%</div>
            </div>
          </el-popover>
          <el-dropdown @command="handleDropdownCommand">
            <span class="user-info">
              <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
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
                <span>实时飞行状态</span>
                <el-tag type="success">在线</el-tag>
              </div>
            </template>
            <el-table :data="monitorData" stripe style="width: 100%">
              <el-table-column prop="code" label="计划编号" width="180" />
              <el-table-column prop="drone" label="无人机编号" width="140" />
              <el-table-column prop="area" label="当前位置" />
              <el-table-column prop="height" label="高度(m)" width="100" />
              <el-table-column prop="speed" label="速度(m/s)" width="100" />
              <el-table-column label="状态" width="100">
                <template #default="scope">
                  <el-tag type="success">正常</el-tag>
                </template>
              </el-table-column>
            </el-table>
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
  Odometer, VideoCamera, BellFilled, User, SwitchButton, 
  Promotion, Bell, Location, TrendCharts 
} from '@element-plus/icons-vue'

const router = useRouter()
const activeMenu = ref('dashboard')

const menuTitles = {
  dashboard: '工作台',
  monitoring: '实时监控',
  alerts: '告警记录',
  profile: '个人中心'
}

const currentTitle = computed(() => menuTitles[activeMenu.value])

const stats = [
  { title: '执行中任务', value: 6, icon: Location, color: '#3b82f6' },
  { title: '今日告警', value: 2, icon: BellFilled, color: '#ef4444' },
  { title: '在线无人机', value: 15, icon: VideoCamera, color: '#10b981' },
  { title: '累计监控时长', value: '128h', icon: TrendCharts, color: '#f59e0b' }
]

const monitorData = [
  { code: 'FP20240001', drone: 'UAV-001', area: '南京市江宁区 (118.7, 32.0)', height: 120, speed: 5.2 },
  { code: 'FP20240002', drone: 'UAV-003', area: '无锡市滨湖区 (120.2, 31.5)', height: 80, speed: 3.8 },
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
