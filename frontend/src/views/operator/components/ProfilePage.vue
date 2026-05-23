<template>
  <div class="profile-page">
    <!-- 个人资料头部 -->
    <el-card class="profile-header-card" shadow="never">
      <div class="profile-header">
        <div class="profile-user">
          <div class="profile-avatar-wrapper">
            <div class="profile-avatar">
              <img v-if="avatarUrl" :src="avatarUrl" alt="用户头像" @error="handleAvatarError">
              <span v-else>{{ avatarLabel }}</span>
            </div>
            <input ref="avatarInputRef" class="avatar-file-input" type="file" accept="image/*" @change="handleAvatarSelected">
            <button class="avatar-upload-btn" type="button" title="上传头像" @click="avatarInputRef?.click()">
              <el-icon><Upload /></el-icon>
            </button>
            <div class="avatar-badge"></div>
          </div>
          <div class="profile-title">
            <div class="title-badge">OPERATOR PROFILE</div>
            <h2>{{ profile.realName || '无人机操作人员' }}</h2>
            <p class="profile-desc">当前账号用于飞行计划创建、空域校验、无人机关联和本人计划状态跟踪。</p>
            <div class="profile-tags">
              <el-tag type="success" effect="dark" round>
                <el-icon><circle-check /></el-icon>
                账号正常
              </el-tag>
              <el-tag effect="dark" round>
                <el-icon><user /></el-icon>
                操作人员
              </el-tag>
              <el-tag type="info" effect="dark" round>
                <el-icon><office-building /></el-icon>
                {{ profile.department || '飞行计划管理' }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="profile-summary-panel">
          <div class="summary-card summary-card-highlight">
            <span class="summary-label">资料完整度</span>
            <strong class="summary-value">{{ profileCompletion }}%</strong>
            <p>基础信息越完整，协同审批越顺畅。</p>
          </div>
          <div class="summary-card">
            <span class="summary-label">绑定无人机</span>
            <strong class="summary-value">{{ stats.droneCount || 0 }}</strong>
            <p>当前可直接使用的无人机数量。</p>
          </div>
          <div class="summary-card">
            <span class="summary-label">任务表现</span>
            <strong class="summary-value">{{ stats.approvalRate || 0 }}%</strong>
            <p>已完成审批计划的通过情况。</p>
          </div>
        </div>

        <div class="profile-actions">
          <el-button type="primary" size="large" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑资料
          </el-button>
          <el-button size="large" @click="showSettingsDialog = true">
            <el-icon><Setting /></el-icon>
            设置
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-section">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-1">
          <div class="stat-icon">
            <el-icon><document /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">累计计划</span>
            <strong class="stat-value">{{ stats.totalPlanCount || 0 }}</strong>
            <p class="stat-desc">当前账号下的飞行计划总数</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-2">
          <div class="stat-icon">
            <el-icon><trend-charts /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">审批通过率</span>
            <strong class="stat-value">{{ stats.approvalRate || 0 }}%</strong>
            <p class="stat-desc">已完成审批计划的通过情况</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-3">
          <div class="stat-icon">
            <el-icon><video-camera /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">绑定无人机</span>
            <strong class="stat-value">{{ stats.droneCount || 0 }}</strong>
            <p class="stat-desc">当前可关联使用的无人机数量</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-4">
          <div class="stat-icon">
            <el-icon><circle-check /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">安全状态</span>
            <strong class="stat-value">{{ stats.riskRecord || '正常' }}</strong>
            <p class="stat-desc">当前飞行任务风险状态</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 个人资料表单 -->
    <div class="profile-grid content-section">
      <div class="profile-grid-main">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon">
                  <el-icon><user /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">BASIC INFO</span>
                  <h3>个人资料</h3>
                </div>
              </div>
              <el-button type="primary" link @click="showEditDialog = true">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
            </div>
          </template>
          <el-descriptions :column="2" border class="modern-descriptions">
            <el-descriptions-item label="登录账号">
              <div class="desc-value">
                <el-icon><user-filled /></el-icon>
                {{ profile.username || '-' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="真实姓名">
              <div class="desc-value">
                <el-icon><avatar /></el-icon>
                {{ profile.realName || '-' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              <div class="desc-value">
                <el-icon><phone /></el-icon>
                {{ profile.phone || '未设置' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              <div class="desc-value">
                <el-icon><message /></el-icon>
                {{ profile.email || '未设置' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="所属部门">
              <div class="desc-value">
                <el-icon><office-building /></el-icon>
                {{ profile.department || '-' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="角色">
              <div class="desc-value">
                <el-icon><star /></el-icon>
                {{ profile.role || '-' }}
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card class="drone-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon drone-icon">
                  <el-icon><video-camera /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">BOUND UAV</span>
                  <h3>绑定无人机</h3>
                </div>
              </div>
              <el-button type="primary" size="small" @click="showUavDialog = true">
                <el-icon><plus /></el-icon>
                添加无人机
              </el-button>
            </div>
          </template>
          <el-table :data="drones" stripe class="modern-table">
            <el-table-column prop="uavId" label="无人机ID" width="120">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><document /></el-icon>
                  <span>{{ row.uavId ?? '-' }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="code" label="无人机编号" width="140">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><cpu /></el-icon>
                  <span>{{ row.code }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="model" label="型号" min-width="150">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><monitor /></el-icon>
                  <span>{{ row.model }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="110">
              <template #default="{ row }">
                <el-tag :type="row.tag" effect="light" round>
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row }">
                <el-popconfirm title="确定要解绑该无人机吗？" @confirm="handleUnbind(row)">
                  <template #reference>
                    <el-button type="danger" link size="small">
                      <el-icon><delete /></el-icon>
                      解绑
                    </el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>

      <div class="profile-grid-side">
        <el-card class="security-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon security-icon">
                  <el-icon><lock /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">SECURITY</span>
                  <h3>账号安全</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="security-list">
            <div class="security-item" @click="showPasswordDialog = true">
              <div class="item-left">
                <div class="item-icon password-icon">
                  <el-icon><key /></el-icon>
                </div>
                <div class="item-content">
                  <strong>登录密码</strong>
                  <p>建议定期修改密码，保护账号安全</p>
                </div>
              </div>
              <el-button type="primary" plain size="small">
                修改
              </el-button>
            </div>
            <div class="security-item">
              <div class="item-left">
                <div class="item-icon phone-icon">
                  <el-icon><phone /></el-icon>
                </div>
                <div class="item-content">
                  <strong>手机号绑定</strong>
                  <p>{{ profile.phone || '暂未填写手机号' }}</p>
                </div>
              </div>
              <el-tag :type="profile.phone ? 'success' : 'warning'" effect="dark" round>
                {{ profile.phone ? '已绑定' : '未绑定' }}
              </el-tag>
            </div>
            <div class="security-item">
              <div class="item-left">
                <div class="item-icon status-icon">
                  <el-icon><circle-check /></el-icon>
                </div>
                <div class="item-content">
                  <strong>账号状态</strong>
                  <p>当前账号可正常提交飞行计划</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>正常</el-tag>
            </div>
          </div>
        </el-card>

        <el-card class="certificate-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon cert-icon">
                  <el-icon><medal /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">CERTIFICATION</span>
                  <h3>飞行资质</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="certificate-list">
            <div class="certificate-item">
              <div class="cert-left">
                <div class="cert-icon-wrapper">
                  <el-icon><credit-card /></el-icon>
                </div>
                <div class="cert-content">
                  <strong>实名信息认证</strong>
                  <p>用于确认操作人员身份信息</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>已认证</el-tag>
            </div>
            <div class="certificate-item">
              <div class="cert-left">
                <div class="cert-icon-wrapper pilot-icon">
                  <el-icon><avatar /></el-icon>
                </div>
                <div class="cert-content">
                  <strong>无人机驾驶员资质</strong>
                  <p>AOPA / UTC 等证书信息</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>有效</el-tag>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 编辑资料弹窗 -->
    <el-dialog
      v-model="showEditDialog"
      title="编辑个人资料"
      width="600px"
      :close-on-click-modal="false"
      class="modern-dialog"
    >
      <el-form :model="editForm" label-width="100px" class="edit-form">
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名">
            <template #prefix>
              <el-icon><avatar /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editForm.phone" placeholder="请输入联系电话">
            <template #prefix>
              <el-icon><phone /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱">
            <template #prefix>
              <el-icon><message /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="editForm.department" placeholder="请输入所属部门">
            <template #prefix>
              <el-icon><office-building /></el-icon>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProfile">保存</el-button>
      </template>
    </el-dialog>

    <!-- 添加无人机弹窗 -->
    <el-dialog
      v-model="showUavDialog"
      title="添加无人机"
      width="520px"
      :close-on-click-modal="false"
      class="modern-dialog"
    >
      <el-form :model="uavForm" label-width="110px" class="edit-form">
        <el-form-item label="无人机编号">
          <el-input v-model="uavForm.uavCode" placeholder="请输入无人机编号">
            <template #prefix>
              <el-icon><cpu /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="uavForm.model" placeholder="请输入无人机型号">
            <template #prefix>
              <el-icon><monitor /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="uavForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="可用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="最近年检日期">
          <el-date-picker
            v-model="uavForm.lastInspectDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择日期"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUavDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateUav">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗 -->
    <el-dialog
      v-model="showPasswordDialog"
      title="修改密码"
      width="500px"
      :close-on-click-modal="false"
      class="modern-dialog"
    >
      <el-form :model="passwordForm" label-width="100px" class="edit-form">
        <el-form-item label="当前密码">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码" show-password>
            <template #prefix>
              <el-icon><lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password>
            <template #prefix>
              <el-icon><key /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password>
            <template #prefix>
              <el-icon><key /></el-icon>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 设置弹窗 -->
    <el-dialog
      v-model="showSettingsDialog"
      title="账号设置"
      width="500px"
      :close-on-click-modal="false"
      class="modern-dialog"
    >
      <div class="settings-content">
        <div class="setting-item">
          <div class="setting-info">
            <strong>消息通知</strong>
            <p>接收飞行计划审批结果通知</p>
          </div>
          <el-switch v-model="settings.notifications" />
        </div>
        <div class="setting-item">
          <div class="setting-info">
            <strong>邮件提醒</strong>
            <p>通过邮件接收重要通知</p>
          </div>
          <el-switch v-model="settings.emailAlerts" />
        </div>
        <div class="setting-item">
          <div class="setting-info">
            <strong>自动保存草稿</strong>
            <p>自动保存飞行计划草稿</p>
          </div>
          <el-switch v-model="settings.autoSave" />
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveSettings">保存设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { 
  Edit, Setting, CircleCheck, User, OfficeBuilding, Document, 
  TrendCharts, VideoCamera, UserFilled, Avatar, Phone, Message, 
  Star, Lock, Key, Plus, Delete, Cpu, Monitor, Medal, CreditCard, Upload
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  profile: {
    type: Object,
    default: () => ({})
  },
  stats: {
    type: Object,
    default: () => ({})
  },
  drones: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['edit', 'change-password', 'create-uav', 'unbind-uav', 'upload-avatar'])
const avatarLoadFailed = ref(false)
const avatarInputRef = ref(null)

const avatarLabel = computed(() => {
  const name = (props.profile.realName || props.profile.username || 'UAV').trim()
  return name ? name.slice(0, 2).toUpperCase() : 'UAV'
})

const avatarUrl = computed(() => (avatarLoadFailed.value ? '' : props.profile.avatarUrl || ''))

const handleAvatarError = () => {
  avatarLoadFailed.value = true
}

const handleAvatarSelected = (event) => {
  const file = event.target.files?.[0]
  event.target.value = ''

  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }

  emit('upload-avatar', file)
}

const profileCompletion = computed(() => {
  const fields = [props.profile.username, props.profile.realName, props.profile.phone, props.profile.email, props.profile.department, props.profile.role]
  const filledCount = fields.filter(Boolean).length
  return Math.round((filledCount / fields.length) * 100)
})

// 弹窗控制
const showEditDialog = ref(false)
const showPasswordDialog = ref(false)
const showSettingsDialog = ref(false)
const showUavDialog = ref(false)

// 编辑表单
const editForm = reactive({
  realName: '',
  phone: '',
  email: '',
  department: ''
})

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const uavForm = reactive({
  uavCode: '',
  model: '',
  status: 1,
  lastInspectDate: ''
})

// 设置
const settings = reactive({
  notifications: true,
  emailAlerts: false,
  autoSave: true
})

// 初始化编辑表单
const initEditForm = () => {
  editForm.realName = props.profile.realName || ''
  editForm.phone = props.profile.phone || ''
  editForm.email = props.profile.email || ''
  editForm.department = props.profile.department || ''
}

// 保存个人资料
const handleSaveProfile = () => {
  emit('edit', { ...editForm })
  showEditDialog.value = false
}

// 修改密码
const handleChangePassword = () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请填写所有字段')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  emit('change-password', { ...passwordForm })
}

// 保存设置
const handleSaveSettings = () => {
  ElMessage.success('设置保存成功')
  showSettingsDialog.value = false
}

// 解绑无人机
const handleUnbind = (row) => {
  emit('unbind-uav', row)
}

const handleCreateUav = () => {
  if (!uavForm.uavCode || !uavForm.model) {
    ElMessage.warning('请填写无人机编号和型号')
    return
  }

  emit('create-uav', { ...uavForm })
}

function resetPasswordForm() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

function resetUavForm() {
  uavForm.uavCode = ''
  uavForm.model = ''
  uavForm.status = 1
  uavForm.lastInspectDate = ''
}

function closePasswordDialog() {
  showPasswordDialog.value = false
  resetPasswordForm()
}

function closeUavDialog() {
  showUavDialog.value = false
  resetUavForm()
}

// 监听弹窗打开，初始化表单
watch(showEditDialog, (val) => {
  if (val) initEditForm()
})

watch(
  () => props.profile.avatarUrl,
  () => {
    avatarLoadFailed.value = false
  }
)

defineExpose({
  closePasswordDialog,
  closeUavDialog
})
</script>

<style scoped>
/* 所有样式已移至 profile-components.css 公共文件中 */
</style>
