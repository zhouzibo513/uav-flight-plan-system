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
            <div class="title-badge">APPROVER PROFILE</div>
            <h2>{{ profile.realName || '审批人员' }}</h2>
            <p class="profile-desc">当前账号用于飞行计划合规性审核、审批意见维护和审批流程跟踪。</p>
            <div class="profile-tags">
              <el-tag type="success" effect="dark" round>
                <el-icon><circle-check /></el-icon>
                账号正常
              </el-tag>
              <el-tag effect="dark" round>
                <el-icon><user /></el-icon>
                审批人员
              </el-tag>
              <el-tag type="info" effect="dark" round>
                <el-icon><office-building /></el-icon>
                {{ profile.department || '飞行审批组' }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="profile-summary-panel">
          <div class="summary-card summary-card-highlight">
            <span class="summary-label">待审批</span>
            <strong class="summary-value">{{ stats.pending }}</strong>
            <p>当前待处理计划数量。</p>
          </div>
          <div class="summary-card">
            <span class="summary-label">已处理</span>
            <strong class="summary-value">{{ stats.completed }}</strong>
            <p>累计完成审批记录。</p>
          </div>
          <div class="summary-card">
            <span class="summary-label">通过率</span>
            <strong class="summary-value">{{ stats.passRate }}%</strong>
            <p>已完成审批计划的通过情况。</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-section">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-1">
          <div class="stat-icon">
            <el-icon><document-checked /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">待审批</span>
            <strong class="stat-value">{{ stats.pending }}</strong>
            <p class="stat-desc">当前待处理计划</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-2">
          <div class="stat-icon">
            <el-icon><circle-check-filled /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">已处理</span>
            <strong class="stat-value">{{ stats.completed }}</strong>
            <p class="stat-desc">累计审批记录</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-3">
          <div class="stat-icon">
            <el-icon><trend-charts /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">通过率</span>
            <strong class="stat-value">{{ stats.passRate }}%</strong>
            <p class="stat-desc">已完成审批计划的通过情况</p>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-4">
          <div class="stat-icon">
            <el-icon><connection /></el-icon>
          </div>
          <div class="stat-content">
            <span class="stat-label">实时状态</span>
            <strong class="stat-value">{{ stats.onlineStatus }}</strong>
            <p class="stat-desc">审批消息接收状态</p>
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
            <el-descriptions-item label="审批层级">
              <div class="desc-value">
                <el-icon><star /></el-icon>
                {{ profile.level || '-' }}
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card class="permission-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon permission-icon">
                  <el-icon><lock /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">PERMISSION</span>
                  <h3>审批权限</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="permission-list">
            <div class="permission-item">
              <div class="permission-left">
                <div class="permission-icon-wrap">
                  <el-icon><document-checked /></el-icon>
                </div>
                <div class="permission-content">
                  <strong>待审批计划查看</strong>
                  <p>查看待审批的飞行计划详情</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>
                <el-icon><check /></el-icon>
                已授权
              </el-tag>
            </div>
            <div class="permission-item">
              <div class="permission-left">
                <div class="permission-icon-wrap">
                  <el-icon><warning /></el-icon>
                </div>
                <div class="permission-content">
                  <strong>风险研判辅助</strong>
                  <p>辅助进行飞行计划风险评估</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>
                <el-icon><check /></el-icon>
                已授权
              </el-tag>
            </div>
            <div class="permission-item">
              <div class="permission-left">
                <div class="permission-icon-wrap">
                  <el-icon><SelectIcon /></el-icon>
                </div>
                <div class="permission-content">
                  <strong>通过 / 驳回 / 退回补充</strong>
                  <p>对飞行计划进行审批决策</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>
                <el-icon><check /></el-icon>
                已授权
              </el-tag>
            </div>
            <div class="permission-item">
              <div class="permission-left">
                <div class="permission-icon-wrap">
                  <el-icon><connection /></el-icon>
                </div>
                <div class="permission-content">
                  <strong>审批流程跟踪</strong>
                  <p>跟踪已审批计划的流程状态</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>
                <el-icon><check /></el-icon>
                已授权
              </el-tag>
            </div>
          </div>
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
                  <p>当前账号可正常进行审批操作</p>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>正常</el-tag>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { 
  Edit, Setting, CircleCheck, User, OfficeBuilding, 
  DocumentChecked, CircleCheckFilled, TrendCharts, Connection,
  UserFilled, Avatar, Phone, Message, Star, Lock, Check,
  Warning, Select as SelectIcon, Key, Upload
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  avatarUrl: {
    type: String,
    default: ''
  },
  profileData: {
    type: Object,
    default: () => ({
      username: 'approver',
      realName: '审批人员',
      phone: '',
      email: '',
      department: '飞行审批组',
      level: '一级审批'
    })
  },
  profileStats: {
    type: Object,
    default: () => ({
      pending: 0,
      completed: 0,
      passRate: 0,
      onlineStatus: '正常'
    })
  }
})

const emit = defineEmits(['upload-avatar'])

const profile = ref({ ...props.profileData })
const stats = ref({ ...props.profileStats })

watch(() => props.profileData, (val) => {
  profile.value = { ...val }
}, { immediate: true, deep: true })

watch(() => props.profileStats, (val) => {
  stats.value = { ...val }
}, { immediate: true, deep: true })

const showEditDialog = ref(false)
const showSettingsDialog = ref(false)
const showPasswordDialog = ref(false)
const avatarInputRef = ref(null)
const avatarLoadFailed = ref(false)

const avatarLabel = computed(() => {
  const name = (profile.value.realName || profile.value.username || 'APV').trim()
  return name.length >= 2 ? name.slice(0, 2) : name.toUpperCase()
})

const displayAvatarUrl = computed(() => (avatarLoadFailed.value ? '' : props.avatarUrl || ''))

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

watch(
  () => props.avatarUrl,
  () => {
    avatarLoadFailed.value = false
  }
)
</script>

<style scoped>
.stats-section :deep(.el-col) {
  display: flex;
}

/* 审批权限图标背景色 */
.permission-item:nth-child(1) .permission-icon-wrap {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.permission-item:nth-child(2) .permission-icon-wrap {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}
.permission-item:nth-child(3) .permission-icon-wrap {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}
.permission-item:nth-child(4) .permission-icon-wrap {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}
</style>
