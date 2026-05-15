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
        <el-menu-item index="create">
          <el-icon><Plus /></el-icon>
          <span>新建计划</span>
        </el-menu-item>
        <el-menu-item index="myPlans">
          <el-icon><List /></el-icon>
          <span>我的计划</span>
        </el-menu-item>
        <el-menu-item index="airspace">
          <el-icon><MapLocation /></el-icon>
          <span>空域校验</span>
        </el-menu-item>
        <el-menu-item index="drafts">
          <el-icon><Document /></el-icon>
          <span>草稿箱</span>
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
          <el-dropdown @command="handleHeaderCommand">
            <span class="user-info">
              <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
              <span class="username">操作人员</span>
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
        <DashboardPage
          v-show="activeMenu === 'dashboard'"
          :stats="stats"
          :recent-plans="recentPlans"
          :process-steps="processSteps"
          @view-all="activeMenu = 'myPlans'"
        />

        <!-- 新建计划 -->
        <CreatePlanPage
          v-show="activeMenu === 'create'"
          :plan-form="planForm"
          @submit="submitPlan"
          @save-draft="saveDraft"
        />

        <!-- 我的计划 -->
        <MyPlansPage
          v-show="activeMenu === 'myPlans'"
          :plans="myPlans"
          @view="viewPlan"
          @withdraw="withdrawPlan"
        />

        <!-- 空域校验 -->
        <AirspaceCheckPage
          v-show="activeMenu === 'airspace'"
          :airspace-form="airspaceForm"
          :airspace-result="airspaceResult"
          @check="checkAirspace"
        />

        <!-- 草稿箱 -->
        <DraftsPage
          v-show="activeMenu === 'drafts'"
          :drafts="draftPlans"
          @edit="editDraft"
          @delete="deleteDraft"
        />

        <!-- 个人中心 -->
        <ProfilePage
          v-show="activeMenu === 'profile'"
          :profile="profile"
          :stats="profileStats"
          :drones="boundDrones"
          @edit="handleEditProfile"
        />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Odometer, Plus, List, MapLocation, User, SwitchButton, Bell,
  Promotion, Document, TrendCharts, Clock 
} from '@element-plus/icons-vue'

import DashboardPage from './components/DashboardPage.vue'
import CreatePlanPage from './components/CreatePlanPage.vue'
import MyPlansPage from './components/MyPlansPage.vue'
import AirspaceCheckPage from './components/AirspaceCheckPage.vue'
import DraftsPage from './components/DraftsPage.vue'
import ProfilePage from './components/ProfilePage.vue'

const router = useRouter()
const activeMenu = ref('dashboard')

const menuTitles = {
  dashboard: '工作台',
  create: '新建计划',
  myPlans: '我的计划',
  airspace: '空域校验',
  drafts: '草稿箱',
  profile: '个人中心'
}

const currentTitle = ref('工作台')

// 统计数据
const stats = [
  { title: '累计计划', value: 128, desc: '当前账号下的飞行计划总数', icon: Document, color: '#3b82f6' },
  { title: '待审批', value: 5, desc: '等待审批人员审核', icon: Clock, color: '#f59e0b' },
  { title: '已通过', value: 112, desc: '已通过审批可执行', icon: TrendCharts, color: '#10b981' },
  { title: '草稿箱', value: 11, desc: '未提交的计划草稿', icon: List, color: '#6366f1' }
]

// 流程步骤
const processSteps = [
  '填写计划名称、任务类型、飞行区域、飞行时间、飞行高度和任务描述',
  '关联无人机和驾驶员信息',
  '执行空域环境合规性校验',
  '预览计划并提交审批'
]

// 最近计划
const recentPlans = [
  { code: 'FP20240001', type: '电力巡检', area: '南京市江宁区', time: '2024-05-20 14:00', status: '待审批', tag: 'warning' },
  { code: 'FP20240002', type: '航拍测绘', area: '无锡市滨湖区', time: '2024-05-21 09:30', status: '已通过', tag: 'success' },
  { code: 'FP20240003', type: '物流配送', area: '苏州市工业园区', time: '2024-05-22 16:00', status: '待审批', tag: 'warning' },
]

// 我的计划
const myPlans = ref([
  { code: 'FP20240001', name: '电力巡检任务', type: '电力巡检', area: '南京市江宁区', submitTime: '2024-05-20 14:00', status: '待审批', tag: 'warning' },
  { code: 'FP20240002', name: '航拍测绘任务', type: '航拍测绘', area: '无锡市滨湖区', submitTime: '2024-05-21 09:30', status: '已通过', tag: 'success' },
  { code: 'FP20240003', name: '物流配送任务', type: '物流配送', area: '苏州市工业园区', submitTime: '2024-05-22 16:00', status: '已驳回', tag: 'danger' },
])

// 新建计划表单
const planForm = ref({
  name: '',
  type: '',
  area: '',
  time: [],
  description: ''
})

// 空域校验表单
const airspaceForm = ref({
  area: '',
  height: 120,
  time: []
})

const airspaceResult = ref(null)

// 草稿箱
const draftPlans = ref([
  { name: '未命名草稿', type: '电力巡检', area: '南京市', updateTime: '2024-05-22 10:00' },
  { name: '航拍任务草稿', type: '航拍测绘', area: '无锡市', updateTime: '2024-05-21 15:30' }
])

// 绑定无人机
const boundDrones = ref([
  { code: 'UAV-001', model: 'M350 RTK', status: '可用', tag: 'success' },
  { code: 'UAV-002', model: 'Mavic 3', status: '维护中', tag: 'warning' }
])

// 个人资料
const profile = ref({
  username: 'operator',
  realName: '无人机操作人员',
  phone: '',
  email: '',
  department: '飞行计划管理',
  role: '操作人员'
})

const profileStats = ref({
  totalPlanCount: 128,
  approvalRate: 87,
  droneCount: 2,
  riskRecord: '正常'
})

// 菜单选择
const handleMenuSelect = (index) => {
  activeMenu.value = index
  currentTitle.value = menuTitles[index]
}

// 头部命令
const handleHeaderCommand = (command) => {
  if (command === 'profile') {
    activeMenu.value = 'profile'
    currentTitle.value = '个人中心'
  } else if (command === 'logout') {
    handleLogout()
  }
}

// 退出登录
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

// 提交计划
const submitPlan = () => {
  if (!planForm.value.name || !planForm.value.type) {
    ElMessage.warning('请填写完整的计划信息')
    return
  }
  ElMessage.success('计划已提交审批')
  planForm.value = { name: '', type: '', area: '', time: [], description: '' }
}

// 保存草稿
const saveDraft = () => {
  ElMessage.success('草稿已保存')
  planForm.value = { name: '', type: '', area: '', time: [], description: '' }
}

// 查看计划
const viewPlan = (row) => {
  ElMessage.info(`查看计划：${row.code}`)
}

// 撤回计划
const withdrawPlan = (row) => {
  ElMessageBox.confirm(`确定要撤回计划 ${row.code} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('计划已撤回')
  })
}

// 空域校验
const checkAirspace = () => {
  if (!airspaceForm.value.area) {
    ElMessage.warning('请输入飞行区域')
    return
  }
  
  ElMessage.info('正在进行空域校验...')
  
  setTimeout(() => {
    airspaceResult.value = {
      title: '校验通过',
      type: 'success',
      message: `飞行区域 ${airspaceForm.value.area} 空域环境正常，允许飞行。`
    }
  }, 1000)
}

// 编辑草稿
const editDraft = (row) => {
  ElMessage.info(`编辑草稿：${row.name}`)
  activeMenu.value = 'create'
  currentTitle.value = '新建计划'
}

// 删除草稿
const deleteDraft = (row) => {
  ElMessageBox.confirm(`确定要删除草稿 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('草稿已删除')
  })
}

// 编辑个人资料
const handleEditProfile = (formData) => {
  // 更新个人资料
  if (formData.realName) profile.value.realName = formData.realName
  if (formData.phone) profile.value.phone = formData.phone
  if (formData.email) profile.value.email = formData.email
  if (formData.department) profile.value.department = formData.department
  
  // TODO: 调用API保存个人资料
  console.log('保存个人资料:', formData)
}
</script>

<style>
/* 所有公共样式已移至 dashboard-components.css */
/* 此文件仅保留特定角色的自定义样式（如果有） */
</style>
