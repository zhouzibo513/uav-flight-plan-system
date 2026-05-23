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
          <el-icon><odometer /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="pending">
          <el-icon><document-checked /></el-icon>
          <span>待审批计划</span>
        </el-menu-item>
        <el-menu-item index="risk">
          <el-icon><warning /></el-icon>
          <span>风险研判</span>
        </el-menu-item>
        <el-menu-item index="history">
          <el-icon><tickets /></el-icon>
          <span>审批记录</span>
        </el-menu-item>
        <el-menu-item index="tracking">
          <el-icon><connection /></el-icon>
          <span>流程跟踪</span>
        </el-menu-item>
        <el-menu-item index="profile">
          <el-icon><user /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>

      <div class="logout-area">
        <el-button type="danger" plain class="logout-btn" @click="handleLogout">
          <el-icon><switch-button /></el-icon>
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
              <el-avatar :size="32" :src="avatarUrl || defaultAvatarUrl" />
              <span class="username">审批人员</span>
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
        <approver-dashboard
          v-if="activeMenu === 'dashboard'"
          :stats="stats"
          :pending-plans="pendingPlans"
          @view-pending="activeMenu = 'pending'"
          @view-history="activeMenu = 'history'"
          @review="handleReview"
        />

        <!-- 待审批计划 -->
        <pending-plans-page
          v-else-if="activeMenu === 'pending'"
          :plans="pendingPlans"
          :loading="loading"
          :total="total"
          :pending-count="pendingCount"
          :high-risk-count="highRiskCount"
          @refresh="handleRefresh"
          @review="handleReview"
          @view="handleView"
        />

        <!-- 风险研判 -->
        <risk-assessment-page
          v-else-if="activeMenu === 'risk'"
          :plans="riskPlans"
          :loading="loading"
          :total="total"
          :high-risk-count="riskHighCount"
          :time-alert-count="riskTimeAlert"
          :pending-count="riskPendingCount"
          @refresh="handleRefresh"
          @assess="handleAssess"
          @view="handleView"
        />

        <!-- 审批记录 -->
        <audit-history-page
          v-else-if="activeMenu === 'history'"
          :records="auditRecords"
          :loading="loading"
          :total="total"
          :passed-count="passedCount"
          :rejected-count="rejectedCount"
          :returned-count="returnedCount"
          @refresh="handleRefresh"
          @view="handleView"
          @detail="handleView"
        />

        <!-- 流程跟踪 -->
        <flow-tracking-page
          v-else-if="activeMenu === 'tracking'"
          :plans="trackingPlans"
          :loading="loading"
          :total="total"
          :pending-count="trackingPendingCount"
          :completed-count="trackingCompletedCount"
          :total-count="trackingTotalCount"
          @refresh="handleRefresh"
        />

        <!-- 个人中心 -->
        <approver-profile
          v-else-if="activeMenu === 'profile'"
          :avatar-url="avatarUrl"
          @upload-avatar="handleUploadAvatar"
        />

        <!-- 其他页面占位 -->
        <el-card v-else class="content-box">
          <el-empty :description="`这里是 ${currentTitle} 页面`" />
        </el-card>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Odometer, DocumentChecked, Warning, Tickets, Connection, User, SwitchButton, 
  Bell, Clock, CircleCheck, TrendCharts
} from '@element-plus/icons-vue'
import ApproverDashboard from './components/ApproverDashboard.vue'
import PendingPlansPage from './components/PendingPlansPage.vue'
import RiskAssessmentPage from './components/RiskAssessmentPage.vue'
import AuditHistoryPage from './components/AuditHistoryPage.vue'
import FlowTrackingPage from './components/FlowTrackingPage.vue'
import ApproverProfile from './components/ApproverProfile.vue'
import { getApproverDashboard } from '@/api/approver'
import { clearAuthState } from '@/utils/auth'
import { getAvatar, uploadAvatar } from '@/api/avatar'

const router = useRouter()
const activeMenu = ref('dashboard')
const defaultAvatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const avatarUrl = ref('')

const menuTitles = {
  dashboard: '工作台',
  pending: '待审批计划',
  risk: '风险研判',
  history: '审批记录',
  tracking: '流程跟踪',
  profile: '个人中心'
}

const currentTitle = computed(() => menuTitles[activeMenu.value])

const stats = ref([
  { 
    title: '待审批计划', 
    value: '0',
    desc: '等待当前账号处理',
    icon: Clock,
    gradient: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)'
  },
  { 
    title: '今日已处理', 
    value: '0', 
    desc: '通过、驳回或退回补充',
    icon: CircleCheck,
    gradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)'
  },
  { 
    title: '累计计划', 
    value: '0', 
    desc: '系统内飞行计划总数',
    icon: Warning,
    gradient: 'linear-gradient(135deg, #ef4444 0%, #dc2626 100%)'
  },
  { 
    title: '平均审批耗时', 
    value: '0', 
    desc: '单位：小时',
    icon: TrendCharts,
    gradient: 'linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%)'
  }
])

const pendingPlans = ref([
  { 
    code: 'PLAN-2024-001', 
    name: '电力巡检任务', 
    type: '电力巡检', 
    submitter: '张三', 
    area: '南京市江宁区', 
    height: 120, 
    submitTime: '2024-05-22 10:30', 
    riskLevel: '低风险', 
    riskTag: 'success' 
  },
  { 
    code: 'PLAN-2024-002', 
    name: '航拍测绘任务', 
    type: '航拍测绘', 
    submitter: '李四', 
    area: '无锡市滨湖区', 
    height: 150, 
    submitTime: '2024-05-22 14:20', 
    riskLevel: '中风险', 
    riskTag: 'warning' 
  },
  { 
    code: 'PLAN-2024-003', 
    name: '应急救援演练', 
    type: '应急救援', 
    submitter: '王五', 
    area: '苏州市工业园区', 
    height: 200, 
    submitTime: '2024-05-21 09:15', 
    riskLevel: '高风险', 
    riskTag: 'danger' 
  }
])

const riskPlans = ref([
  { 
    code: 'PLAN-2024-003', 
    name: '应急救援演练', 
    type: '应急救援', 
    submitter: '王五', 
    area: '苏州市工业园区', 
    height: 200, 
    riskLevel: '高风险', 
    riskTag: 'danger',
    riskReason: '飞行高度超过150米，属于敏感空域'
  },
  { 
    code: 'PLAN-2024-004', 
    name: '城市物流配送', 
    type: '物流配送', 
    submitter: '赵六', 
    area: '南京市玄武区', 
    height: 180, 
    riskLevel: '高风险', 
    riskTag: 'danger',
    riskReason: '城市中心区域人口密集'
  },
  { 
    code: 'PLAN-2024-002', 
    name: '航拍测绘任务', 
    type: '航拍测绘', 
    submitter: '李四', 
    area: '无锡市滨湖区', 
    height: 150, 
    riskLevel: '中风险', 
    riskTag: 'warning',
    riskReason: '飞行区域靠近机场净空区'
  }
])

const auditRecords = ref([
  { 
    code: 'PLAN-2024-001', 
    name: '电力巡检任务', 
    type: '电力巡检', 
    submitter: '张三', 
    area: '南京市江宁区', 
    auditTime: '2024-05-22 11:00', 
    result: '已通过', 
    resultTag: 'success',
    remark: '飞行计划合理，风险可控，同意执行'
  },
  { 
    code: 'PLAN-2024-002', 
    name: '航拍测绘任务', 
    type: '航拍测绘', 
    submitter: '李四', 
    area: '无锡市滨湖区', 
    auditTime: '2024-05-22 15:30', 
    result: '已退回', 
    resultTag: 'warning',
    remark: '飞行区域靠近机场净空区，需要补充相关材料'
  },
  { 
    code: 'PLAN-2024-003', 
    name: '应急救援演练', 
    type: '应急救援', 
    submitter: '王五', 
    area: '苏州市工业园区', 
    auditTime: '2024-05-21 10:15', 
    result: '已驳回', 
    resultTag: 'danger',
    remark: '飞行高度超过150米，属于敏感空域，不符合规定'
  }
])

const trackingPlans = ref([
  { 
    code: 'PLAN-2024-001', 
    name: '电力巡检任务', 
    submitter: '张三', 
    status: '已通过', 
    statusTag: 'success',
    timeline: [
      { 
        time: '2024-05-22 10:30', 
        title: '提交飞行计划', 
        description: '操作员提交飞行计划',
        type: 'primary',
        status: '已完成',
        statusTag: 'success'
      },
      { 
        time: '2024-05-22 10:35', 
        title: '系统初审', 
        description: '系统自动校验基础信息完整性',
        type: 'primary',
        status: '已通过',
        statusTag: 'success'
      },
      { 
        time: '2024-05-22 10:40', 
        title: '风险研判', 
        description: '自动评估飞行风险等级为低风险',
        type: 'primary',
        status: '已完成',
        statusTag: 'success'
      },
      { 
        time: '2024-05-22 11:00', 
        title: '审批员审核', 
        description: '审批员审核通过，飞行计划合理，风险可控',
        type: 'success',
        status: '已通过',
        statusTag: 'success'
      }
    ]
  },
  { 
    code: 'PLAN-2024-002', 
    name: '航拍测绘任务', 
    submitter: '李四', 
    status: '待审批', 
    statusTag: 'warning',
    timeline: [
      { 
        time: '2024-05-22 14:20', 
        title: '提交飞行计划', 
        description: '操作员提交飞行计划',
        type: 'primary',
        status: '已完成',
        statusTag: 'success'
      },
      { 
        time: '2024-05-22 14:25', 
        title: '系统初审', 
        description: '系统自动校验基础信息完整性',
        type: 'primary',
        status: '已通过',
        statusTag: 'success'
      },
      { 
        time: '2024-05-22 14:30', 
        title: '风险研判', 
        description: '自动评估飞行风险等级为中风险',
        type: 'warning',
        status: '已完成',
        statusTag: 'warning'
      },
      { 
        time: '2024-05-22 15:00', 
        title: '审批员审核', 
        description: '等待审批员审核',
        type: 'warning',
        status: '待审核',
        statusTag: 'warning',
        hollow: true
      }
    ]
  },
  { 
    code: 'PLAN-2024-003', 
    name: '应急救援演练', 
    submitter: '王五', 
    status: '已驳回', 
    statusTag: 'danger',
    timeline: [
      { 
        time: '2024-05-21 09:15', 
        title: '提交飞行计划', 
        description: '操作员提交飞行计划',
        type: 'primary',
        status: '已完成',
        statusTag: 'success'
      },
      { 
        time: '2024-05-21 09:20', 
        title: '系统初审', 
        description: '系统自动校验基础信息完整性',
        type: 'primary',
        status: '已通过',
        statusTag: 'success'
      },
      { 
        time: '2024-05-21 09:25', 
        title: '风险研判', 
        description: '自动评估飞行风险等级为高风险',
        type: 'danger',
        status: '已完成',
        statusTag: 'danger'
      },
      { 
        time: '2024-05-21 10:15', 
        title: '审批员审核', 
        description: '审批员驳回：飞行高度超过150米，属于敏感空域',
        type: 'danger',
        status: '已驳回',
        statusTag: 'danger'
      }
    ]
  }
])

const loading = ref(false)
const total = ref(3)
const pendingCount = ref(3)
const highRiskCount = ref(1)

const riskHighCount = ref(2)
const riskTimeAlert = ref(1)
const riskPendingCount = ref(3)

const trackingPendingCount = ref(1)
const trackingCompletedCount = ref(2)
const trackingTotalCount = ref(3)

const passedCount = ref(1)
const rejectedCount = ref(1)
const returnedCount = ref(1)

async function loadDashboard() {
  try {
    const data = await getApproverDashboard()

    stats.value = [
      {
        title: '待审批计划',
        value: String(data?.pendingReviews ?? data?.pending ?? 0),
        desc: '等待当前账号处理',
        icon: Clock,
        gradient: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)'
      },
      {
        title: '已通过计划',
        value: String(data?.approved ?? 0),
        desc: '审批通过的计划数量',
        icon: CircleCheck,
        gradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)'
      },
      {
        title: '累计计划',
        value: String(data?.totalPlans ?? 0),
        desc: '系统内飞行计划总数',
        icon: Warning,
        gradient: 'linear-gradient(135deg, #ef4444 0%, #dc2626 100%)'
      },
      {
        title: '平均审批耗时',
        value: String(data?.avgReviewTimeHours ?? 0),
        desc: '单位：小时',
        icon: TrendCharts,
        gradient: 'linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%)'
      }
    ]

    pendingCount.value = data?.pendingReviews ?? data?.pending ?? pendingCount.value
    passedCount.value = data?.approved ?? passedCount.value
  } catch (error) {
    console.error(error)
  }
}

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

const handleReview = (row) => {
  ElMessage.info(`正在审核计划：${row.code}`)
}

const handleAssess = (row) => {
  ElMessage.info(`正在研判计划：${row.code}`)
}

const handleView = (row) => {
  ElMessage.info(`查看计划详情：${row.code}`)
}

const handleRefresh = () => {
  loading.value = true
  loadDashboard().finally(() => {
    loading.value = false
    ElMessage.success('刷新成功')
  })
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
    avatarUrl.value = data?.avatarUrl || ''
  } catch (error) {
    console.error(error)
    avatarUrl.value = ''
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
    avatarUrl.value = data?.avatarUrl || ''
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '头像上传失败')
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    clearAuthState()
    ElMessage.success('已退出登录')
    router.push('/login')
  })
}

onMounted(() => {
  loadAvatar()
  loadDashboard()
})
</script>

<style>
/* 所有公共样式已移至 dashboard-components.css */
/* 此文件仅保留特定角色的自定义样式（如果有） */
</style>
