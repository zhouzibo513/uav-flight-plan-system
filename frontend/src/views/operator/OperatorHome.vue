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
              <el-badge :is-dot="unreadCount > 0" class="notification-icon">
                <el-icon :size="20" style="cursor: pointer"><Bell /></el-icon>
              </el-badge>
            </template>
            <div class="notification-content">
              <h4>消息通知</h4>
              <el-empty v-if="notifications.length === 0" description="暂无新消息" :image-size="60" />
              <div v-else class="notification-list">
                <button
                  v-for="item in notifications"
                  :key="item.notifId"
                  class="notification-item"
                  type="button"
                  @click="readNotification(item)"
                >
                  <strong>{{ item.title }}</strong>
                  <span>{{ item.content }}</span>
                  <small>{{ formatDisplayTime(item.createTime) }}</small>
                </button>
              </div>
            </div>
          </el-popover>
          <el-dropdown @command="handleHeaderCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="profile.avatarUrl || defaultAvatarUrl" />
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
          @create-plan="activeMenu = 'create'"
        />

        <!-- 新建计划 -->
        <CreatePlanPage
          v-show="activeMenu === 'create'"
          :plan-form="planForm"
          :uav-options="boundDrones"
          @submit-plan="submitPlan"
          @save-draft="saveDraft"
        />

        <!-- 我的计划 -->
        <MyPlansPage
          v-show="activeMenu === 'myPlans'"
          :query-form="myPlansQuery"
          :plans="myPlans"
          :total="myPlansTotal"
          :page-num="myPlansPageNum"
          :page-size="pageSize"
          @view="viewPlan"
          @withdraw="withdrawPlan"
          @search="handleMyPlansSearch"
          @reset="handleMyPlansReset"
          @page-change="handleMyPlansPageChange"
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
          :query-form="draftQuery"
          :drafts="draftPlans"
          :total="draftPlansTotal"
          :page-num="draftPlansPageNum"
          :page-size="pageSize"
          @edit="editDraft"
          @delete="deleteDraft"
          @search="handleDraftsSearch"
          @reset="handleDraftsReset"
          @page-change="handleDraftsPageChange"
        />

        <!-- 个人中心 -->
        <ProfilePage
          ref="profilePageRef"
          v-show="activeMenu === 'profile'"
          :profile="profile"
          :stats="profileStats"
          :drones="boundDrones"
          @edit="handleEditProfile"
          @change-password="handleChangePassword"
          @create-uav="handleCreateUav"
          @unbind-uav="handleUnbindUav"
          @upload-avatar="handleUploadAvatar"
        />
      </el-main>
    </el-container>

    <el-dialog v-model="detailDialogVisible" title="飞行计划详情" width="720px">
      <el-descriptions v-if="planDetail" :column="2" border>
        <el-descriptions-item label="计划编号">{{ planDetail.planNo }}</el-descriptions-item>
        <el-descriptions-item label="计划名称">{{ planDetail.planName }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ planDetail.taskTypeName }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ planDetail.statusName }}</el-descriptions-item>
        <el-descriptions-item label="飞行高度">{{ planDetail.flightHeight }} 米</el-descriptions-item>
        <el-descriptions-item label="无人机ID">{{ planDetail.uavId }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDisplayTime(planDetail.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatDisplayTime(planDetail.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="空域校验">{{ getAirspaceCheckText(planDetail.airspaceCheckResult) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDisplayTime(planDetail.updateTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="planDetail.auditOpinion" label="审批意见" :span="2">
          <el-tag :type="planDetail.status === 3 ? 'danger' : 'warning'" effect="plain">{{ planDetail.auditOpinion }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="飞行区域" :span="2">{{ planDetail.flightArea || '-' }}</el-descriptions-item>
        <el-descriptions-item label="任务备注" :span="2">{{ planDetail.taskRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="planDetail.airspaceRejectReason" label="校验说明" :span="2">
          {{ planDetail.airspaceRejectReason }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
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
import {
  createOperatorPlan,
  createUav,
  deletePlan,
  getDraftPlans,
  getMyPlans,
  getMyUavs,
  getOperatorDashboard,
  getPlanDetail,
  revertPlanToDraft,
  unbindUav,
  validateAirspace
} from '@/api/operator'
import { getMyNotifications, getUnreadCount, markNotificationRead } from '@/api/notification'
import { changePassword, logout } from '@/api/auth'
import { getUserById, updateMyProfile } from '@/api/user'
import { getAvatar, uploadAvatar } from '@/api/avatar'
import { clearAuthState } from '@/utils/auth'

const router = useRouter()
const activeMenu = ref('dashboard')
const pageSize = 10
const defaultAvatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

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
const stats = ref([
  { title: '累计计划', value: 0, desc: '当前账号下的飞行计划总数', icon: Document, gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: '待审批', value: 0, desc: '等待审批人员审核', icon: Clock, gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { title: '已通过', value: 0, desc: '已通过审批可执行', icon: TrendCharts, gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { title: '空域校验', value: 0, desc: '已完成空域校验的次数', icon: MapLocation, gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])

// 流程步骤
const processSteps = [
  '填写计划名称、任务类型、飞行区域、飞行时间、飞行高度和任务描述',
  '关联无人机和驾驶员信息',
  '执行空域环境合规性校验',
  '预览计划并提交审批'
]

// 最近计划
const recentPlans = ref([])

// 我的计划
const myPlans = ref([])
const myPlansTotal = ref(0)
const myPlansPageNum = ref(1)
const myPlansQuery = ref({
  planNo: '',
  planName: '',
  uavId: '',
  status: ''
})

const draftQuery = ref({
  planNo: '',
  planName: '',
  uavId: ''
})

const detailDialogVisible = ref(false)
const planDetail = ref(null)
const profilePageRef = ref(null)

const notifications = ref([])
const unreadCount = ref(0)
let notificationSource = null

// 新建计划表单
const planForm = ref({
  name: '',
  type: '',
  area: '',
  height: 120,
  uavId: '',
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
const draftPlans = ref([])
const draftPlansTotal = ref(0)
const draftPlansPageNum = ref(1)

// 绑定无人机
const boundDrones = ref([])

// 个人资料
const profile = ref({
  username: 'operator',
  realName: '无人机操作人员',
  phone: '',
  email: '',
  department: '飞行计划管理',
  role: '操作人员',
  avatarUrl: ''
})

const profileStats = ref({
  totalPlanCount: 0,
  approvalRate: 0,
  droneCount: 0,
  riskRecord: '正常'
})

const taskTypeMap = {
  '测绘': 0,
  '巡检': 1,
  '物流': 2,
  '其它': 3
}

function getStatusTag(status) {
  const text = String(status || '')
  if (text.includes('通过')) return 'success'
  if (text.includes('驳回')) return 'danger'
  if (text.includes('补充')) return 'warning'
  if (text.includes('待')) return 'warning'
  if (text.includes('草稿')) return 'info'
  return ''
}

function formatDateTime(value) {
  if (!value) return ''
  const date = value instanceof Date ? value : new Date(value)
  const pad = (num) => String(num).padStart(2, '0')

  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

function formatDisplayTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}

function getAirspaceCheckText(value) {
  if (value === 0) return '通过'
  if (value === 1) return '不通过'
  return '未校验'
}

function resetPlanForm() {
  planForm.value = { name: '', type: '', area: '', height: 120, uavId: '', time: [], description: '' }
}

function normalizeUavId(value) {
  const text = String(value || '').trim()
  const numberText = text.match(/\d+$/)?.[0] || text

  return Number(numberText)
}

function mapRecentPlan(item) {
  return {
    code: item.planNumber || item.code || '-',
    type: item.taskType || item.type || '-',
    area: item.flightArea || item.area || '-',
    time: item.planTime || item.submitTime || '-',
    status: item.status || '-',
    tag: getStatusTag(item.status)
  }
}

function mapBoundUav(item) {
  const statusValue = Number(item?.status)
  const isEnabled = statusValue === 1

  return {
    uavId: item?.uavId,
    code: item?.uavCode || item?.code || '-',
    model: item?.model || '-',
    status: isEnabled ? '可用' : '停用',
    tag: isEnabled ? 'success' : 'info'
  }
}

async function loadDashboard() {
  const data = await getOperatorDashboard()

  stats.value = [
    { title: '累计计划', value: data?.totalPlans ?? 0, desc: '当前账号下的飞行计划总数', icon: Document, gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
    { title: '待审批', value: data?.pending ?? 0, desc: '等待审批人员审核', icon: Clock, gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
    { title: '已通过', value: data?.approved ?? 0, desc: '已通过审批可执行', icon: TrendCharts, gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
    { title: '空域校验', value: data?.airspaceChecks ?? 0, desc: '已完成空域校验的次数', icon: MapLocation, gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
  ]

  recentPlans.value = (data?.recentPlans || []).map(mapRecentPlan)
  profileStats.value.totalPlanCount = data?.totalPlans ?? 0
  profileStats.value.approvalRate = data?.totalPlans ? Math.round(((data?.approved ?? 0) / data.totalPlans) * 100) : 0
}

function buildMyPlansQuery() {
  const query = { pageNum: myPlansPageNum.value, pageSize }
  const planNo = String(myPlansQuery.value.planNo || '').trim()
  const planName = String(myPlansQuery.value.planName || '').trim()
  const uavIdText = String(myPlansQuery.value.uavId || '').trim()
  const statusValue = myPlansQuery.value.status

  if (planNo) query.planNo = planNo
  if (planName) query.planName = planName
  if (uavIdText) query.uavId = Number(uavIdText)
  if (statusValue !== '' && statusValue !== null && statusValue !== undefined) query.status = Number(statusValue)

  return query
}

async function loadMyPlans() {
  const data = await getMyPlans(buildMyPlansQuery())
  myPlans.value = (data?.records || []).map((item) => ({
    ...item,
    tag: item.tag || getStatusTag(item.status)
  }))
  myPlansTotal.value = Number(data?.total || 0)
}

async function loadDraftPlans() {
  const data = await getDraftPlans(buildDraftsQuery())
  draftPlans.value = (data?.records || []).map((item) => ({
    ...item,
    updateTime: item.updateTime || item.submitTime,
    tag: item.tag || getStatusTag(item.status)
  }))
  draftPlansTotal.value = Number(data?.total || 0)
}

function buildDraftsQuery() {
  const query = { pageNum: draftPlansPageNum.value, pageSize }
  const planNo = String(draftQuery.value.planNo || '').trim()
  const planName = String(draftQuery.value.planName || '').trim()
  const uavIdText = String(draftQuery.value.uavId || '').trim()

  if (planNo) query.planNo = planNo
  if (planName) query.planName = planName
  if (uavIdText) query.uavId = Number(uavIdText)

  return query
}

const handleDraftsSearch = async () => {
  draftPlansPageNum.value = 1
  await loadDraftPlans()
}

const handleDraftsReset = async () => {
  draftQuery.value = {
    planNo: '',
    planName: '',
    uavId: ''
  }
  draftPlansPageNum.value = 1
  await loadDraftPlans()
}

async function loadNotifications() {
  const [listData, unreadData] = await Promise.all([
    getMyNotifications({ pageNum: 1, pageSize: 6 }),
    getUnreadCount()
  ])
  notifications.value = listData?.records || []
  unreadCount.value = Number(unreadData?.unreadCount || 0)
}

async function loadProfile() {
  const rawUser = localStorage.getItem('uav_user')
  if (!rawUser) return

  try {
    const savedUser = JSON.parse(rawUser)
    if (!savedUser?.userId) return

    const data = await getUserById(savedUser.userId)
    const avatarData = await getAvatar(savedUser.userId).catch(() => null)
    profile.value = {
      username: data?.username || savedUser.username || '',
      realName: data?.realName || '',
      phone: data?.phone || '',
      email: data?.email || '',
      department: profile.value.department,
      role: '操作人员',
      avatarUrl: avatarData?.avatarUrl || data?.avatar || ''
    }
  } catch (error) {
    console.error(error)
  }
}

async function loadBoundDrones() {
  const data = await getMyUavs()
  boundDrones.value = (data || []).map(mapBoundUav)
  profileStats.value.droneCount = boundDrones.value.length
}

function handlePlanCreateError(error) {
  if (error?.data?.reason === 'UAV_NOT_BOUND' || String(error?.message || '').includes('未绑定指定无人机')) {
    ElMessage.warning('当前选择的无人机未绑定到你的账号，请先到个人中心绑定后再创建计划')
    activeMenu.value = 'profile'
    currentTitle.value = '个人中心'
    return
  }

  if (error?.data?.reason === 'ROLE_MISMATCH' || error?.code === 403) {
    ElMessage.error('当前账号角色不符合操作人员权限，无法创建飞行计划')
    return
  }

  ElMessage.error(error?.message || '飞行计划创建失败')
}

async function loadOperatorData() {
  try {
    await Promise.all([loadDashboard(), loadMyPlans(), loadDraftPlans(), loadNotifications(), loadProfile(), loadBoundDrones()])
  } catch (error) {
    console.error(error)
  }
}

function connectNotifications() {
  const token = localStorage.getItem('uav_token')
  if (!token || notificationSource) return

  notificationSource = new EventSource(`/api/notifications/stream?token=${encodeURIComponent(token)}`)

  notificationSource.onmessage = () => {
    loadNotifications()
  }

  notificationSource.onerror = () => {
    notificationSource?.close()
    notificationSource = null
  }
}

async function readNotification(item) {
  if (item?.notifId && item.isRead !== 1) {
    await markNotificationRead(item.notifId)
    await loadNotifications()
  }
}

// 菜单选择
const handleMenuSelect = (index) => {
  activeMenu.value = index
  currentTitle.value = menuTitles[index]

  if (index === 'myPlans') {
    loadMyPlans()
  } else if (index === 'drafts') {
    loadDraftPlans()
  }
}

const handleMyPlansPageChange = (page) => {
  myPlansPageNum.value = page
  loadMyPlans()
}

const handleMyPlansSearch = async () => {
  myPlansPageNum.value = 1
  await loadMyPlans()
}

const handleMyPlansReset = async () => {
  myPlansQuery.value = {
    planNo: '',
    planName: '',
    uavId: '',
    status: ''
  }
  myPlansPageNum.value = 1
  await loadMyPlans()
}

const handleDraftsPageChange = (page) => {
  draftPlansPageNum.value = page
  loadDraftPlans()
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
  }).then(async () => {
    try {
      await logout()
    } catch (e) {
      console.warn('logout API failed', e)
    }
    notificationSource?.close()
    notificationSource = null
    clearAuthState()
    ElMessage.success('已退出登录')
    router.push('/login')
  })
}

// 提交计划
const submitPlan = async () => {
  if (!planForm.value.name || !planForm.value.type || !planForm.value.time?.length || !planForm.value.uavId) {
    ElMessage.warning('请填写完整的计划信息')
    return
  }

  if (!boundDrones.value.length) {
    ElMessage.warning('你还没有绑定无人机，请先到个人中心绑定后再创建计划')
    activeMenu.value = 'profile'
    currentTitle.value = '个人中心'
    return
  }

  try {
    await createOperatorPlan({
      planName: planForm.value.name,
      taskType: taskTypeMap[planForm.value.type] ?? 3,
      flightHeight: planForm.value.height,
      startTime: formatDateTime(planForm.value.time[0]),
      endTime: formatDateTime(planForm.value.time[1]),
      uavId: normalizeUavId(planForm.value.uavId),
      taskRemark: planForm.value.description,
      status: 1,
      flightArea: planForm.value.area
    })

    ElMessage.success('计划已提交审批')
    resetPlanForm()
    await loadOperatorData()
    activeMenu.value = 'myPlans'
    currentTitle.value = '我的计划'
  } catch (error) {
    console.error(error)
    handlePlanCreateError(error)
  }
}

// 保存草稿
const saveDraft = async () => {
  if (!planForm.value.name || !planForm.value.type || !planForm.value.time?.length || !planForm.value.uavId) {
    ElMessage.warning('请填写计划名称、任务类型、计划时间和无人机ID')
    return
  }

  if (!boundDrones.value.length) {
    ElMessage.warning('你还没有绑定无人机，请先到个人中心绑定后再创建计划')
    activeMenu.value = 'profile'
    currentTitle.value = '个人中心'
    return
  }

  try {
    await createOperatorPlan({
      planName: planForm.value.name,
      taskType: taskTypeMap[planForm.value.type] ?? 3,
      flightHeight: planForm.value.height,
      startTime: formatDateTime(planForm.value.time[0]),
      endTime: formatDateTime(planForm.value.time[1]),
      uavId: normalizeUavId(planForm.value.uavId),
      taskRemark: planForm.value.description,
      status: 0,
      flightArea: planForm.value.area
    })

    ElMessage.success('草稿已保存')
    resetPlanForm()
    await loadOperatorData()
  } catch (error) {
    console.error(error)
    handlePlanCreateError(error)
  }
}

// 查看计划
const viewPlan = async (row) => {
  try {
    planDetail.value = await getPlanDetail(row.planId)
    detailDialogVisible.value = true
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '获取计划详情失败')
  }
}

// 撤回计划
const withdrawPlan = (row) => {
  ElMessageBox.confirm(`确定要撤回计划 ${row.code} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await revertPlanToDraft(row.planId)
    ElMessage.success('计划已撤回至草稿箱')
    await loadOperatorData()
  })
}

// 空域校验
const checkAirspace = () => {
  if (!airspaceForm.value.area) {
    ElMessage.warning('请输入飞行区域')
    return
  }

  validateAirspace({
    areaWkt: airspaceForm.value.area,
    altitude: airspaceForm.value.height
  }).then((data) => {
    const allowed = Boolean(data?.allowed)
    airspaceResult.value = {
      title: allowed ? '校验通过' : '校验不通过',
      type: allowed ? 'success' : 'error',
      message: allowed ? '当前飞行区域未命中禁飞区。' : '当前飞行区域与禁飞区存在冲突。',
      conflicts: data?.conflicts || []
    }
    loadNotifications()
  }).catch((error) => {
    console.error(error)
    ElMessage.error(error.message || '空域校验失败')
  })
}

// 编辑草稿
const editDraft = (row) => {
  planForm.value = {
    name: row.name || '',
    type: row.type || '',
    area: row.area || '',
    height: 120,
    uavId: row.uavId || '',
    time: [],
    description: ''
  }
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
    deletePlan(row.planId).then(async () => {
      ElMessage.success('草稿已删除')
      await loadOperatorData()
    }).catch((error) => {
      console.error(error)
      ElMessage.error(error.message || '草稿删除失败')
    })
  })
}

// 编辑个人资料
const handleEditProfile = async (formData) => {
  try {
    await updateMyProfile({
      realName: formData.realName,
      phone: formData.phone,
      email: formData.email
    })
    profile.value = {
      ...profile.value,
      realName: formData.realName,
      phone: formData.phone,
      email: formData.email,
      department: formData.department
    }
    ElMessage.success('个人资料更新成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '个人资料更新失败')
  }
}

const handleChangePassword = async (formData) => {
  try {
    await changePassword(formData)
    ElMessage.success('密码修改成功')
    profilePageRef.value?.closePasswordDialog()
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '密码修改失败')
  }
}

const handleCreateUav = async (formData) => {
  try {
    await createUav(formData)
    await loadBoundDrones()
    profilePageRef.value?.closeUavDialog()
    ElMessage.success('无人机添加成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '无人机添加失败')
  }
}

const handleUnbindUav = async (row) => {
  if (!row?.uavId) {
    ElMessage.warning('当前无人机缺少后端ID，无法解绑')
    return
  }

  try {
    await unbindUav(row.uavId)
    await loadBoundDrones()
    ElMessage.success('无人机解绑成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '无人机解绑失败')
  }
}

const handleUploadAvatar = async (file) => {
  const rawUser = localStorage.getItem('uav_user')

  try {
    const savedUser = rawUser ? JSON.parse(rawUser) : null
    if (!savedUser?.userId) {
      ElMessage.warning('当前用户信息缺少用户ID，无法上传头像')
      return
    }

    const data = await uploadAvatar(savedUser.userId, file)
    profile.value.avatarUrl = data?.avatarUrl || ''
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.message || '头像上传失败')
  }
}

onMounted(() => {
  loadOperatorData()
  connectNotifications()
})

onBeforeUnmount(() => {
  notificationSource?.close()
  notificationSource = null
})
</script>

<style>
/* 所有公共样式已移至 dashboard-components.css */
/* 此文件仅保留特定角色的自定义样式（如果有） */
.notification-list {
  display: grid;
  gap: 8px;
  max-height: 280px;
  overflow: auto;
}

.notification-item {
  width: 100%;
  display: grid;
  gap: 4px;
  padding: 10px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
  text-align: left;
  cursor: pointer;
}

.notification-item:hover {
  background: #f8fafc;
}

.notification-item strong {
  color: #0f172a;
  font-size: 14px;
}

.notification-item span {
  color: #475569;
  font-size: 13px;
}

.notification-item small {
  color: #94a3b8;
}
</style>
