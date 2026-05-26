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
          <el-popover placement="bottom" width="320" trigger="click">
            <template #reference>
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><bell /></el-icon>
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
              <el-avatar :size="32" :src="avatarUrl || defaultAvatarUrl" />
              <span class="username">{{ profileData.realName || '审批人员' }}</span>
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
          :pending-plans="dashboardPendingPlans"
          @view-pending="activeMenu = 'pending'"
          @view-history="activeMenu = 'history'"
          @review="handleReview"
        />

        <!-- 待审批计划 -->
        <pending-plans-page
          v-else-if="activeMenu === 'pending'"
          :plans="pendingPlans"
          :loading="pendingLoading"
          :total="pendingTotal"
          :pending-count="pendingCount"
          :high-risk-count="pendingHighRiskCount"
          @refresh="loadPendingPlans()"
          @review="handleReview"
          @view="handleView"
          @search="handlePendingSearch"
          @reset="handlePendingReset"
          @page-change="handlePendingPageChange"
        />

        <!-- 风险研判 -->
        <risk-assessment-page
          v-else-if="activeMenu === 'risk'"
          :plans="riskPlans"
          :loading="riskLoading"
          :total="riskTotal"
          :high-risk-count="riskHighCount"
          :time-alert-count="riskTimeAlert"
          :pending-count="riskPendingCount"
          @refresh="loadRiskPlans()"
          @assess="handleAssess"
          @view="handleView"
          @search="handleRiskSearch"
          @reset="handleRiskReset"
          @page-change="handleRiskPageChange"
        />

        <!-- 审批记录 -->
        <audit-history-page
          v-else-if="activeMenu === 'history'"
          :records="auditRecords"
          :loading="auditLoading"
          :total="auditTotal"
          :passed-count="auditPassedCount"
          :rejected-count="auditRejectedCount"
          :returned-count="auditReturnedCount"
          @refresh="loadAuditRecords()"
          @view="handleView"
          @detail="handleView"
          @search="handleAuditSearch"
          @reset="handleAuditReset"
          @page-change="handleAuditPageChange"
        />

        <!-- 流程跟踪 -->
        <flow-tracking-page
          v-else-if="activeMenu === 'tracking'"
          :plans="trackingPlans"
          :loading="trackingLoading"
          :total="trackingTotal"
          :pending-count="trackingPendingCount"
          :completed-count="trackingCompletedCount"
          :total-count="trackingTotalCount"
          :timeline="trackingTimeline"
          @refresh="loadTrackingPlans()"
          @search="handleTrackingSearch"
          @reset="handleTrackingReset"
          @page-change="handleTrackingPageChange"
          @select-plan="handleSelectPlan"
        />

        <!-- 个人中心 -->
        <approver-profile
          v-else-if="activeMenu === 'profile'"
          :avatar-url="avatarUrl"
          :profile-data="profileData"
          :profile-stats="profileStats"
          @update-profile="handleUpdateProfile"
          @change-password="handleChangePassword"
          @upload-avatar="handleUploadAvatar"
        />

        <el-card v-else class="content-box">
          <el-empty :description="`这里是 ${currentTitle} 页面`" />
        </el-card>
      </el-main>
    </el-container>

    <!-- 审批对话框 -->
    <el-dialog v-model="reviewDialogVisible" title="飞行计划审批" width="680px" :close-on-click-modal="false" class="review-dialog">
      <template v-if="reviewPlan">
        <div class="review-section">
          <div class="review-section-title">
            <el-icon><document-checked /></el-icon>
            <span>计划基本信息</span>
          </div>
          <el-descriptions :column="2" border size="small" class="review-desc">
            <el-descriptions-item label="计划编号" label-class-name="review-label">
              <div class="desc-value-cell">{{ reviewPlan.code }}</div>
            </el-descriptions-item>
            <el-descriptions-item label="计划名称" label-class-name="review-label">
              <div class="desc-value-cell">{{ reviewPlan.name }}</div>
            </el-descriptions-item>
            <el-descriptions-item label="提交人" label-class-name="review-label">
              <div class="desc-value-cell">{{ reviewPlan.submitter }}</div>
            </el-descriptions-item>
            <el-descriptions-item label="任务类型" label-class-name="review-label">
              <div class="desc-value-cell">{{ reviewPlan.type }}</div>
            </el-descriptions-item>
            <el-descriptions-item label="飞行区域" label-class-name="review-label">
              <div class="desc-value-cell">{{ reviewPlan.area }}</div>
            </el-descriptions-item>
            <el-descriptions-item label="飞行高度" label-class-name="review-label">
              <div class="desc-value-cell">{{ reviewPlan.height }}m</div>
            </el-descriptions-item>
            <el-descriptions-item label="风险等级" :span="2" label-class-name="review-label">
              <el-tag :type="reviewPlan.riskTag" effect="dark" round size="small">{{ reviewPlan.riskLevel }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="review-section">
          <div class="review-section-title">
            <el-icon><edit /></el-icon>
            <span>审批意见</span>
          </div>
          <el-input
            v-model="reviewOpinion"
            type="textarea"
            :rows="4"
            placeholder="请输入审批意见，请详细说明审批结论及依据..."
            class="review-opinion-input"
            maxlength="500"
            show-word-limit
          />
        </div>
      </template>
      <template #footer>
        <div class="review-footer">
          <el-button @click="reviewDialogVisible = false">取消</el-button>
          <div class="review-actions">
            <el-button type="warning" :loading="reviewSubmitting" :icon="Refresh" @click="handleReturnPlan">退回补充</el-button>
            <el-button type="danger" :loading="reviewSubmitting" :icon="CircleClose" @click="handleRejectPlan">驳回</el-button>
            <el-button type="success" :loading="reviewSubmitting" :icon="CircleCheck" @click="handleApprovePlan">审核通过</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 计划详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="飞行计划详情" width="700px" :close-on-click-modal="false">
      <template v-if="planDetail">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="计划编号">{{ planDetail.planNo }}</el-descriptions-item>
          <el-descriptions-item label="计划名称">{{ planDetail.planName }}</el-descriptions-item>
          <el-descriptions-item label="提交人">{{ planDetail.submitter || '-' }}</el-descriptions-item>
          <el-descriptions-item label="任务类型">{{ planDetail.taskTypeName }}</el-descriptions-item>
          <el-descriptions-item label="飞行高度">{{ planDetail.flightHeight }}m</el-descriptions-item>
          <el-descriptions-item label="飞行状态">
            <el-tag :type="planDetail.status === 1 ? 'warning' : planDetail.status === 2 ? 'success' : planDetail.status === 3 ? 'danger' : 'info'" effect="dark" round>
              {{ planDetail.statusName }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="飞行区域" :span="2">{{ planDetail.flightArea || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ planDetail.startTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ planDetail.endTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="任务备注" :span="2">{{ planDetail.taskRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="空域检查">
            <el-tag v-if="planDetail.airspaceCheckResult === 0" type="success" effect="dark" round>通过</el-tag>
            <el-tag v-else-if="planDetail.airspaceCheckResult === 1" type="danger" effect="dark" round>驳回</el-tag>
            <el-tag v-else type="info" effect="dark" round>待审核</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ planDetail.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 16px;">
          <h4 style="margin-bottom: 12px;">审批流程时间线</h4>
          <el-timeline v-if="detailTimeline.length > 0">
            <el-timeline-item
              v-for="(step, index) in detailTimeline"
              :key="index"
              :timestamp="step.time"
              placement="top"
              :type="step.type"
              :hollow="step.hollow"
            >
              <div class="timeline-step">
                <h5>{{ step.title }}</h5>
                <p>{{ step.description }}</p>
                <el-tag v-if="step.status" :type="step.statusTag" size="small" effect="plain">{{ step.status }}</el-tag>
              </div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无审批流程记录" :image-size="60" />
        </div>
      </template>
      <div v-else-if="detailLoading" style="text-align:center;padding:40px">
        <el-icon class="is-loading" :size="24"><Loading /></el-icon>
        <p>加载中...</p>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button v-if="planDetail && planDetail.status === 1" type="primary" @click="handleReviewFromDetail">去审批</el-button>
      </template>
    </el-dialog>

    <!-- 风险研判对话框 -->
    <el-dialog v-model="assessDialogVisible" title="风险研判" width="600px" :close-on-click-modal="false">
      <template v-if="assessPlan">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="计划编号">{{ assessPlan.code }}</el-descriptions-item>
          <el-descriptions-item label="计划名称">{{ assessPlan.name }}</el-descriptions-item>
          <el-descriptions-item label="提交人">{{ assessPlan.submitter }}</el-descriptions-item>
          <el-descriptions-item label="任务类型">{{ assessPlan.type }}</el-descriptions-item>
          <el-descriptions-item label="飞行高度">{{ assessPlan.height }}m</el-descriptions-item>
          <el-descriptions-item label="飞行区域" :span="2">{{ assessPlan.area }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="assessPlan.riskTag" effect="dark" round>{{ assessPlan.riskLevel }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="风险原因">{{ assessPlan.riskReason || '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-alert
          style="margin-top:16px"
          :title="assessPlan.riskLevel === '高风险' ? '建议驳回该计划' : assessPlan.riskLevel === '中风险' ? '建议要求补充材料后审批' : '风险可控，可正常审批'"
          :type="assessPlan.riskLevel === '高风险' ? 'error' : assessPlan.riskLevel === '中风险' ? 'warning' : 'success'"
          show-icon
          :closable="false"
        />
      </template>
      <template #footer>
        <el-button @click="assessDialogVisible = false">关闭</el-button>
        <el-button v-if="assessPlan" type="primary" @click="handleReviewFromAssess">去审批</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Odometer, DocumentChecked, Warning, Tickets, Connection, User, SwitchButton,
  Bell, Clock, CircleCheck, TrendCharts, Loading, Edit, Refresh, CircleClose
} from '@element-plus/icons-vue'
import ApproverDashboard from './components/ApproverDashboard.vue'
import PendingPlansPage from './components/PendingPlansPage.vue'
import RiskAssessmentPage from './components/RiskAssessmentPage.vue'
import AuditHistoryPage from './components/AuditHistoryPage.vue'
import FlowTrackingPage from './components/FlowTrackingPage.vue'
import ApproverProfile from './components/ApproverProfile.vue'
import {
  getApproverDashboard,
  getPendingPlans,
  getPlanDetail,
  getAuditRecords,
  getTrackingPlans,
  getPlanTimeline,
  approvePlan,
  rejectPlan,
  returnPlan,
  getApproverProfileStats
} from '@/api/approver'
import { clearAuthState } from '@/utils/auth'
import { logout, changePassword } from '@/api/auth'
import { getAvatar, uploadAvatar } from '@/api/avatar'
import { getUserById, updateMyProfile } from '@/api/user'
import { getMyNotifications, getUnreadCount, markNotificationRead } from '@/api/notification'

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

// 用户信息
const profileData = ref({
  username: '-',
  realName: '审批人员',
  phone: '',
  email: '',
  department: '飞行审批组',
  level: '一级审批'
})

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
  if (item?.notifId && item.isRead !== 1) {
    await markNotificationRead(item.notifId)
    await loadNotifications()
  }
}

// 仪表盘
const stats = ref([])
const dashboardPendingPlans = ref([])

// 待审批计划
const pendingPlans = ref([])
const pendingLoading = ref(false)
const pendingTotal = ref(0)
const pendingCount = ref(0)
const pendingHighRiskCount = ref(0)
const pendingQuery = ref({ pageNum: 1, pageSize: 10 })

// 风险研判
const riskPlans = ref([])
const riskLoading = ref(false)
const riskTotal = ref(0)
const riskHighCount = ref(0)
const riskTimeAlert = ref(0)
const riskPendingCount = ref(0)
const riskQuery = ref({ pageNum: 1, pageSize: 10 })

// 审批记录
const auditRecords = ref([])
const auditLoading = ref(false)
const auditTotal = ref(0)
const auditPassedCount = ref(0)
const auditRejectedCount = ref(0)
const auditReturnedCount = ref(0)
const auditQuery = ref({ pageNum: 1, pageSize: 10 })

// 流程跟踪
const trackingPlans = ref([])
const trackingLoading = ref(false)
const trackingTotal = ref(0)
const trackingPendingCount = ref(0)
const trackingCompletedCount = ref(0)
const trackingTotalCount = ref(0)
const trackingTimeline = ref([])
const trackingQuery = ref({ pageNum: 1, pageSize: 10 })

// 个人中心
const profileStats = ref({ pending: 0, completed: 0, passRate: 0, onlineStatus: '正常' })

// 审批对话框
const reviewDialogVisible = ref(false)
const reviewPlan = ref(null)
const reviewOpinion = ref('')
const reviewSubmitting = ref(false)

// 计划详情对话框
const detailDialogVisible = ref(false)
const planDetail = ref(null)
const detailLoading = ref(false)
const detailTimeline = ref([])

// 风险研判对话框
const assessDialogVisible = ref(false)
const assessPlan = ref(null)

// ========== 面板切换 ==========
function handleMenuSelect(index) {
  activeMenu.value = index
  switch (index) {
    case 'dashboard': loadDashboard(); break
    case 'pending': loadPendingPlans(); break
    case 'risk': loadRiskPlans(); break
    case 'history': loadAuditRecords(); break
    case 'tracking': loadTrackingPlans(); break
    case 'profile': loadProfile(); break
  }
}

function handleDropdownCommand(command) {
  if (command === 'profile') {
    activeMenu.value = 'profile'
    loadProfile()
  } else if (command === 'logout') {
    handleLogout()
  }
}

// ========== 仪表盘 ==========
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
        title: '今日已处理',
        value: String(data?.approved ?? 0),
        desc: '通过、驳回或退回补充',
        icon: CircleCheck,
        gradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)'
      },
      {
        title: '风险预警',
        value: String(data?.airspaceChecks ?? 0),
        desc: '高风险待审批计划',
        icon: Warning,
        gradient: 'linear-gradient(135deg, #ef4444 0%, #dc2626 100%)'
      },
      {
        title: '时效预警',
        value: '0',
        desc: '超时或即将超时计划',
        icon: TrendCharts,
        gradient: 'linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%)'
      }
    ]
    pendingCount.value = data?.pendingReviews ?? data?.pending ?? 0
  } catch (error) {
    console.error('仪表盘数据加载失败', error)
    ElMessage.error('仪表盘数据加载失败')
    stats.value = []
  }
  try {
    const res = await getPendingPlans({ pageNum: 1, pageSize: 5 })
    dashboardPendingPlans.value = res?.records || []
  } catch (e) {
    dashboardPendingPlans.value = []
  }
}

// ========== 待审批计划 ==========
async function loadPendingPlans() {
  pendingLoading.value = true
  try {
    const res = await getPendingPlans({
      pageNum: pendingQuery.value.pageNum,
      pageSize: pendingQuery.value.pageSize,
      planNo: pendingQuery.value.planNo,
      taskType: pendingQuery.value.taskType,
      riskLevel: pendingQuery.value.riskLevel
    })
    pendingPlans.value = res?.records || []
    pendingTotal.value = res?.total || 0
    pendingHighRiskCount.value = res?.records?.filter(p => p.riskLevel === '高风险').length || 0
  } catch (error) {
    console.error(error)
    pendingPlans.value = []
  } finally {
    pendingLoading.value = false
  }
}

function handlePendingSearch(params) {
  pendingQuery.value = { ...pendingQuery.value, ...params }
  loadPendingPlans()
}

function handlePendingReset() {
  pendingQuery.value = { pageNum: 1, pageSize: 10 }
  loadPendingPlans()
}

function handlePendingPageChange(params) {
  pendingQuery.value.pageNum = params.pageNum
  pendingQuery.value.pageSize = params.pageSize
  loadPendingPlans()
}

// ========== 风险研判 ==========
async function loadRiskPlans() {
  riskLoading.value = true
  try {
    const res = await getPendingPlans({
      pageNum: riskQuery.value.pageNum,
      pageSize: riskQuery.value.pageSize,
      planNo: riskQuery.value.search || riskQuery.value.planNo,
      riskLevel: riskQuery.value.riskLevel
    })
    const records = res?.records || []
    riskPlans.value = records.map(p => ({
      ...p,
      riskReason: p.riskLevel === '高风险'
        ? '飞行高度超过150米，属于敏感空域'
        : p.riskLevel === '中风险'
          ? '飞行区域靠近禁飞区或人口密集区'
          : '飞行条件良好'
    }))
    riskTotal.value = res?.total || 0
    riskHighCount.value = records.filter(p => p.riskLevel === '高风险').length
    riskPendingCount.value = records.length
  } catch (error) {
    console.error(error)
    riskPlans.value = []
  } finally {
    riskLoading.value = false
  }
}

function handleRiskSearch(params) {
  riskQuery.value = { ...riskQuery.value, ...params }
  loadRiskPlans()
}

function handleRiskReset() {
  riskQuery.value = { pageNum: 1, pageSize: 10 }
  loadRiskPlans()
}

function handleRiskPageChange(params) {
  riskQuery.value.pageNum = params.pageNum
  riskQuery.value.pageSize = params.pageSize
  loadRiskPlans()
}

// ========== 审批记录 ==========
async function loadAuditRecords() {
  auditLoading.value = true
  try {
    const res = await getAuditRecords({
      pageNum: auditQuery.value.pageNum,
      pageSize: auditQuery.value.pageSize,
      search: auditQuery.value.search,
      result: auditQuery.value.result
    })
    auditRecords.value = res?.records || []
    auditTotal.value = res?.total || 0
    const all = res?.records || []
    auditPassedCount.value = all.filter(r => r.result === '已通过').length
    auditRejectedCount.value = all.filter(r => r.result === '已驳回').length
    auditReturnedCount.value = all.filter(r => r.result === '已退回').length
  } catch (error) {
    console.error(error)
    auditRecords.value = []
  } finally {
    auditLoading.value = false
  }
}

function handleAuditSearch(params) {
  auditQuery.value = { ...auditQuery.value, ...params }
  loadAuditRecords()
}

function handleAuditReset() {
  auditQuery.value = { pageNum: 1, pageSize: 10 }
  loadAuditRecords()
}

function handleAuditPageChange(params) {
  auditQuery.value.pageNum = params.pageNum
  auditQuery.value.pageSize = params.pageSize
  loadAuditRecords()
}

// ========== 流程跟踪 ==========
async function loadTrackingPlans() {
  trackingLoading.value = true
  try {
    const res = await getTrackingPlans({
      pageNum: trackingQuery.value.pageNum,
      pageSize: trackingQuery.value.pageSize,
      search: trackingQuery.value.search,
      status: trackingQuery.value.status
    })
    trackingPlans.value = res?.records || []
    trackingTotal.value = res?.total || 0
    trackingTotalCount.value = res?.total || 0
    const all = res?.records || []
    trackingPendingCount.value = all.filter(p => p.status === '待审批' || p.status === '审批中').length
    trackingCompletedCount.value = all.filter(p => p.status === '已通过' || p.status === '已驳回').length
    trackingTimeline.value = []
  } catch (error) {
    console.error(error)
    trackingPlans.value = []
  } finally {
    trackingLoading.value = false
  }
}

function handleTrackingSearch(params) {
  const statusMap = { '待审批': 1, '审批中': 4, '已通过': 2, '已驳回': 3 }
  trackingQuery.value = {
    ...trackingQuery.value,
    ...params,
    status: params.status ? statusMap[params.status] : undefined
  }
  loadTrackingPlans()
}

function handleTrackingReset() {
  trackingQuery.value = { pageNum: 1, pageSize: 10 }
  loadTrackingPlans()
}

function handleTrackingPageChange(params) {
  trackingQuery.value.pageNum = params.pageNum
  trackingQuery.value.pageSize = params.pageSize
  loadTrackingPlans()
}

async function handleSelectPlan(row) {
  if (!row?.planId) return
  try {
    const timeline = await getPlanTimeline(row.planId)
    trackingTimeline.value = timeline || []
  } catch (error) {
    console.error(error)
    trackingTimeline.value = []
  }
}

// ========== 个人中心 ==========
async function loadProfile() {
  try {
    const userId = getCurrentUserId()
    if (userId) {
      const user = await getUserById(userId)
      if (user) {
        profileData.value = {
          username: user.username || '-',
          realName: user.realName || '审批人员',
          phone: user.phone || '',
          email: user.email || '',
          department: '飞行审批组',
          level: '一级审批'
        }
      }
    }
    const stats = await getApproverProfileStats()
    if (stats) {
      profileStats.value = {
        pending: stats.pending ?? 0,
        completed: stats.completed ?? 0,
        passRate: stats.passRate ?? 0,
        onlineStatus: stats.onlineStatus || '正常'
      }
    }
  } catch (error) {
    console.error(error)
  }
}

// ========== 计划详情 ==========
async function handleView(row) {
  if (!row?.planId) return
  detailDialogVisible.value = true
  detailLoading.value = true
  planDetail.value = null
  detailTimeline.value = []
  try {
    const res = await getPlanDetail(row.planId)
    planDetail.value = res
    const timeline = await getPlanTimeline(row.planId)
    detailTimeline.value = timeline || []
  } catch (error) {
    console.error(error)
    ElMessage.error('加载计划详情失败')
    detailDialogVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function handleReviewFromDetail() {
  detailDialogVisible.value = false
  if (planDetail.value) {
    handleReview({
      planId: planDetail.value.planId,
      code: planDetail.value.planNo,
      name: planDetail.value.planName,
      submitter: planDetail.value.submitter || '-',
      type: planDetail.value.taskTypeName,
      area: planDetail.value.flightArea,
      height: planDetail.value.flightHeight,
      riskLevel: planDetail.value.flightHeight > 150 ? '高风险' : planDetail.value.flightHeight > 100 ? '中风险' : '低风险',
      riskTag: planDetail.value.flightHeight > 150 ? 'danger' : planDetail.value.flightHeight > 100 ? 'warning' : 'success'
    })
  }
}

// ========== 风险研判 ==========
function handleAssess(row) {
  assessPlan.value = row
  assessDialogVisible.value = true
}

function handleReviewFromAssess() {
  assessDialogVisible.value = false
  if (assessPlan.value) {
    handleReview(assessPlan.value)
  }
}

// ========== 审批操作 ==========
function handleReview(row) {
  reviewPlan.value = row
  reviewOpinion.value = ''
  reviewDialogVisible.value = true
}

async function handleApprovePlan() {
  if (!reviewPlan.value) return
  if (!reviewOpinion.value.trim()) {
    ElMessage.warning('请填写审批意见')
    return
  }
  reviewSubmitting.value = true
  try {
    await approvePlan(reviewPlan.value.planId, { opinion: reviewOpinion.value })
    ElMessage.success('已审核通过')
    reviewDialogVisible.value = false
    loadPendingPlans()
    loadDashboard()
  } catch (error) {
    ElMessage.error(error.message || '审批操作失败')
  } finally {
    reviewSubmitting.value = false
  }
}

async function handleRejectPlan() {
  if (!reviewPlan.value) return
  if (!reviewOpinion.value.trim()) {
    ElMessage.warning('请填写审批意见')
    return
  }
  reviewSubmitting.value = true
  try {
    await rejectPlan(reviewPlan.value.planId, { opinion: reviewOpinion.value })
    ElMessage.success('已驳回')
    reviewDialogVisible.value = false
    loadPendingPlans()
    loadDashboard()
  } catch (error) {
    ElMessage.error(error.message || '驳回操作失败')
  } finally {
    reviewSubmitting.value = false
  }
}

async function handleReturnPlan() {
  if (!reviewPlan.value) return
  if (!reviewOpinion.value.trim()) {
    ElMessage.warning('请填写审批意见')
    return
  }
  reviewSubmitting.value = true
  try {
    await returnPlan(reviewPlan.value.planId, { opinion: reviewOpinion.value })
    ElMessage.success('已退回补充')
    reviewDialogVisible.value = false
    loadPendingPlans()
    loadDashboard()
  } catch (error) {
    ElMessage.error(error.message || '退回操作失败')
  } finally {
    reviewSubmitting.value = false
  }
}

// ========== 头像 ==========
function getCurrentUserId() {
  try {
    return JSON.parse(localStorage.getItem('uav_user') || '{}')?.userId
  } catch {
    return null
  }
}

async function loadAvatar() {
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

  async function handleUploadAvatar(file) {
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

// ========== 个人资料更新 ==========
const handleUpdateProfile = async (data) => {
  try {
    await updateMyProfile({
      realName: data.realName,
      phone: data.phone,
      email: data.email
    })
    Object.assign(profileData.value, data)
    ElMessage.success('个人资料更新成功')
  } catch (e) {
    ElMessage.error(e.message || '更新失败')
  }
}

// ========== 密码修改 ==========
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

// ========== 退出 ==========
function handleLogout() {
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
  loadDashboard()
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
/* 审批对话框样式 */
.review-dialog .el-dialog__body {
  padding: 20px 24px;
}
.review-section {
  margin-bottom: 20px;
}
.review-section:last-child {
  margin-bottom: 0;
}
.review-section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f3f4f6;
}
.review-section-title .el-icon {
  font-size: 16px;
  color: #3b82f6;
}
.review-desc {
  border-radius: 8px;
  overflow: hidden;
}
.review-desc .el-descriptions__label {
  width: 100px;
  font-weight: 600;
  background: #f9fafb;
  color: #6b7280;
  font-size: 13px;
}
.review-desc .el-descriptions__content {
  color: #1f2937;
  font-weight: 500;
}
.desc-value-cell {
  display: flex;
  align-items: center;
  min-height: 24px;
}
.review-opinion-input .el-textarea__inner {
  border-radius: 8px;
  background: #f9fafb;
  transition: all 0.2s;
}
.review-opinion-input .el-textarea__inner:focus {
  background: #fff;
}
.review-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.review-actions {
  display: flex;
  gap: 10px;
}
.timeline-step {
  background: white;
  padding: 8px 12px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}
.timeline-step h5 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}
.timeline-step p {
  margin: 0 0 6px 0;
  font-size: 13px;
  color: #6b7280;
}
</style>
