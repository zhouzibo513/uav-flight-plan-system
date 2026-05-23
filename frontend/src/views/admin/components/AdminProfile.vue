<template>
  <div class="profile-page">
    <!-- 个人资料头部 -->
    <el-card class="profile-header-card" shadow="never">
      <div class="profile-header">
        <div class="profile-user">
          <div class="profile-avatar-wrapper">
            <div class="profile-avatar">
              <img v-if="displayAvatarUrl" :src="displayAvatarUrl" alt="用户头像" @error="handleAvatarError">
              <span v-else>{{ avatarLabel }}</span>
            </div>
            <input ref="avatarInputRef" class="avatar-file-input" type="file" accept="image/*" @change="handleAvatarSelected">
            <button class="avatar-upload-btn" type="button" title="上传头像" @click="avatarInputRef?.click()">
              <el-icon><Upload /></el-icon>
            </button>
            <div class="avatar-badge"></div>
          </div>
          <div class="profile-title">
            <div class="title-badge">ADMIN PROFILE</div>
            <h2>{{ profile.realName || '系统管理员' }}</h2>
            <p class="profile-desc">拥有系统最高管理权限，负责用户管理、角色权限配置、系统运维等核心工作。</p>
            <div class="profile-tags">
              <el-tag type="success" effect="dark" round>
                <el-icon><CircleCheck /></el-icon>
                账号正常
              </el-tag>
              <el-tag effect="dark" round>
                <el-icon><User /></el-icon>
                管理员
              </el-tag>
              <el-tag type="info" effect="dark" round>
                <el-icon><OfficeBuilding /></el-icon>
                {{ profile.department || '系统管理部' }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="profile-summary-panel">
          <div class="summary-card">
            <span class="summary-label">资料完整度</span>
            <strong class="summary-value">{{ profileCompletion }}%</strong>
            <p>基础信息越完整，系统体验更佳。</p>
          </div>
          <div class="summary-card">
            <span class="summary-label">管理时长</span>
            <strong class="summary-value">{{ stats.adminDuration || '156' }}天</strong>
            <p>累计管理天数</p>
          </div>
          <div class="summary-card">
            <span class="summary-label">操作记录</span>
            <strong class="summary-value">{{ stats.operationCount || '1,256' }}</strong>
            <p>累计操作次数</p>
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
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">管理系统</span>
            <strong class="stat-value">4</strong>
            <p class="stat-desc">监控的系统模块数</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-2">
          <div class="stat-icon">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">管理用户</span>
            <strong class="stat-value">{{ stats.userCount || 42 }}</strong>
            <p class="stat-desc">系统注册用户总数</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-3">
          <div class="stat-icon">
            <el-icon><Lock /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">角色数量</span>
            <strong class="stat-value">{{ stats.roleCount || 4 }}</strong>
            <p class="stat-desc">系统角色种类</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-4">
          <div class="stat-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">系统评分</span>
            <strong class="stat-value">{{ stats.systemScore || 98 }}</strong>
            <p class="stat-desc">系统健康评分</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 个人资料表单 -->
    <div class="profile-grid">
      <div class="profile-grid-main">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon">
                  <el-icon><User /></el-icon>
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
                <el-icon><UserFilled /></el-icon>
                {{ profile.username || '-' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="真实姓名">
              <div class="desc-value">
                <el-icon><Avatar /></el-icon>
                {{ profile.realName || '-' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              <div class="desc-value">
                <el-icon><Phone /></el-icon>
                {{ profile.phone || '未设置' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              <div class="desc-value">
                <el-icon><Message /></el-icon>
                {{ profile.email || '未设置' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="所属部门">
              <div class="desc-value">
                <el-icon><OfficeBuilding /></el-icon>
                {{ profile.department || '-' }}
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="角色">
              <div class="desc-value">
                <el-icon><Star /></el-icon>
                {{ profile.role || '-' }}
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </div>

      <div class="profile-grid-side">
        <el-card class="security-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon security-icon">
                  <el-icon><Lock /></el-icon>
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
                  <el-icon><Key /></el-icon>
                </div>
                <div class="item-content">
                  <strong>登录密码</strong>
                  <p>建议定期修改密码，保护账号安全</p>
                </div>
              </div>
              <el-button type="primary" plain size="small">修改</el-button>
            </div>
            <div class="security-item">
              <div class="item-left">
                <div class="item-icon phone-icon">
                  <el-icon><Phone /></el-icon>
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
                  <el-icon><CircleCheck /></el-icon>
                </div>
                <div class="item-content">
                  <strong>账号状态</strong>
                  <p>当前账号可正常管理系统</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>正常</el-tag>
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
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="editForm.department" placeholder="请输入所属部门" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProfile">保存</el-button>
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
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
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
            <p>接收系统通知和告警信息</p>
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
            <strong>登录验证</strong>
            <p>登录时需要二次验证</p>
          </div>
          <el-switch v-model="settings.twoFactorAuth" />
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
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Setting, CircleCheck, User, OfficeBuilding, UserFilled, Lock, TrendCharts, Avatar, Phone, Message, Star, Key, Upload } from '@element-plus/icons-vue'

const props = defineProps({
  profile: { type: Object, default: () => ({}) }
})

const emit = defineEmits(['update-profile', 'upload-avatar'])
const avatarInputRef = ref(null)
const avatarLoadFailed = ref(false)

// 统计数据
const stats = ref({
  adminDuration: 156,
  operationCount: 1256,
  userCount: 42,
  roleCount: 4,
  systemScore: 98
})

// 弹窗控制
const showEditDialog = ref(false)
const showPasswordDialog = ref(false)
const showSettingsDialog = ref(false)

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

// 设置
const settings = reactive({
  notifications: true,
  emailAlerts: true,
  twoFactorAuth: false
})

// 头像标签
const avatarLabel = computed(() => {
  const name = (props.profile.realName || props.profile.username || '管').trim()
  return name.length >= 2 ? name.slice(0, 2) : name
})

const displayAvatarUrl = computed(() => (avatarLoadFailed.value ? '' : props.profile.avatarUrl || ''))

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

// 资料完整度
const profileCompletion = computed(() => {
  const fields = [props.profile.username, props.profile.realName, props.profile.phone, props.profile.email, props.profile.department]
  const filledCount = fields.filter(Boolean).length
  return Math.round((filledCount / fields.length) * 100)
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
  emit('update-profile', { ...editForm })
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
  ElMessage.success('密码修改成功')
  showPasswordDialog.value = false
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

// 保存设置
const handleSaveSettings = () => {
  ElMessage.success('设置保存成功')
  showSettingsDialog.value = false
}

watch(showEditDialog, (val) => {
  if (val) initEditForm()
})

watch(
  () => props.profile.avatarUrl,
  () => {
    avatarLoadFailed.value = false
  }
)
</script>

<style scoped>
/* 样式继承自 profile-components.css，无需重复定义 */
</style>
