<template>
  <div class="dashboard-page">
    <!-- Hero区域 -->
    <el-card class="hero-card" shadow="never">
      <div class="hero-content">
        <div class="hero-copy">
          <div class="title-badge">MONITOR WORKBENCH</div>
          <h1>监控人员工作台</h1>
          <p>
            实时掌握无人机飞行状态，及时发现并处理异常告警，保障飞行任务安全可控。
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" class="btn-monitor" @click="$emit('enter-monitor')">
              <el-icon class="btn-icon"><VideoCamera /></el-icon>
              进入实时监控
            </el-button>
            <el-button size="large" class="btn-alerts" @click="$emit('view-all-alerts')">
              <el-icon class="btn-icon"><BellFilled /></el-icon>
              查看告警记录
            </el-button>
          </div>
        </div>

        <div class="hero-metrics">
          <div class="hero-mini-card" v-for="item in stats" :key="item.title">
            <div class="mini-card-icon" :style="{ background: item.color }">
              <el-icon :size="24"><component :is="item.icon" /></el-icon>
            </div>
            <span class="mini-label">{{ item.title }}</span>
            <strong class="mini-value">{{ item.value }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 内容区域 - 两栏布局，使用等高布局 -->
    <el-row :gutter="24" class="content-section" style="display: flex; flex-wrap: wrap;">
      <!-- 左侧：正在执行的任务表格 -->
      <el-col :xs="24" :lg="16" style="display: flex; flex-direction: column;">
        <el-card class="panel-card flex-card" shadow="hover" style="flex: 1; display: flex; flex-direction: column;">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon flying-icon">
                  <el-icon><VideoCamera /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">ACTIVE TASKS</span>
                  <h3>正在执行的任务</h3>
                </div>
              </div>
              <el-tag type="success" effect="dark" round>实时更新</el-tag>
            </div>
          </template>
          
          <div style="flex: 1;">
            <el-table :data="activeTasks" stripe class="modern-table" style="width: 100%">
              <el-table-column prop="planNo" label="计划编号" width="140">
                <template #default="{ row }">
                  <div class="table-cell-with-icon">
                    <el-icon><Document /></el-icon>
                    <span>{{ row.planNo }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="planName" label="任务名称" min-width="150">
                <template #default="{ row }">
                  <div class="table-cell-with-icon">
                    <el-icon><Flag /></el-icon>
                    <span>{{ row.planName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="uavCode" label="无人机" width="100">
                <template #default="{ row }">
                  <el-tag size="small" effect="light" round>{{ row.uavCode }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="进度" width="160">
                <template #default="{ row }">
                  <div class="progress-wrapper">
                    <el-progress :percentage="row.progress" :stroke-width="6" :show-text="false" :color="getProgressColor(row.progress)" />
                    <span class="progress-text">{{ row.progress }}%</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="90" align="center">
                <template #default="{ row }">
                  <el-tag type="success" size="small" effect="dark" round>
                    <el-icon><VideoPlay /></el-icon>
                    执行中
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="$emit('select-task', row)">
                    <el-icon><Monitor /></el-icon>
                    监控
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <div v-if="activeTasks.length === 0" class="empty-state">
              <el-empty description="暂无正在执行的任务" :image-size="80" />
            </div>
          </div>
        </el-card>

        <!-- 今日统计摘要卡片 -->
        <el-card class="panel-card mt-20" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon summary-icon">
                  <el-icon><TrendCharts /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">TODAY SUMMARY</span>
                  <h3>今日统计摘要</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="summary-grid">
            <div class="summary-item" v-for="item in todaySummaryItems" :key="item.label">
              <div class="summary-value">{{ item.value }}</div>
              <div class="summary-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：告警通知卡片和系统状态 -->
      <el-col :xs="24" :lg="8" style="display: flex; flex-direction: column;">
        <el-card class="panel-card flex-card" shadow="hover" style="flex: 1; display: flex; flex-direction: column;">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon alert-icon">
                  <el-icon><BellFilled /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">REAL-TIME ALERTS</span>
                  <h3>实时告警</h3>
                </div>
              </div>
              <el-button type="primary" link @click="$emit('view-all-alerts')">
                查看全部
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          
          <!-- 告警统计摘要 -->
          <div class="alert-summary">
            <div class="alert-summary-item" :class="{ active: alertFilter === 'all' }" @click="alertFilter = 'all'">
              <span class="alert-summary-value">{{ recentAlerts.length }}</span>
              <span class="alert-summary-label">全部告警</span>
            </div>
            <div class="alert-summary-item" :class="{ active: alertFilter === 'unread' }" @click="alertFilter = 'unread'">
              <span class="alert-summary-value">{{ unreadCount }}</span>
              <span class="alert-summary-label">未处理</span>
            </div>
            <div class="alert-summary-item" :class="{ active: alertFilter === 'high' }" @click="alertFilter = 'high'">
              <span class="alert-summary-value">{{ highRiskCount }}</span>
              <span class="alert-summary-label">高风险</span>
            </div>
          </div>
          
          <!-- 告警列表 -->
          <div class="alert-list" style="flex: 1;">
            <div 
              v-for="alert in filteredAlerts.slice(0, 5)" 
              :key="alert.id" 
              class="alert-item" 
              :class="{ unread: !alert.isRead, [getAlertClass(alert.type)]: true }"
            >
              <div class="alert-icon-wrapper">
                <div class="alert-icon" :class="getAlertClass(alert.type)">
                  <el-icon><component :is="getAlertIcon(alert.type)" /></el-icon>
                </div>
                <div class="alert-status-dot" v-if="!alert.isRead"></div>
              </div>
              <div class="alert-content">
                <div class="alert-header">
                  <span class="alert-type" :class="getAlertClass(alert.type)">
                    {{ getAlertTypeText(alert.type) }}
                  </span>
                  <span class="alert-time">{{ formatTime(alert.time) }}</span>
                </div>
                <div class="alert-title">{{ alert.title }}</div>
                <div class="alert-footer">
                  <span class="alert-drone">
                    <el-icon><VideoCamera /></el-icon>
                    {{ alert.uavCode }}
                  </span>
                  <el-tag 
                    :type="alert.isRead ? 'info' : 'danger'" 
                    size="small" 
                    effect="light" 
                    round
                  >
                    {{ alert.isRead ? '已读' : '未处理' }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="filteredAlerts.length === 0" class="empty-state">
            <el-empty description="暂无告警记录" :image-size="80" />
          </div>
        </el-card>

        <!-- 系统状态卡片 -->
        <el-card class="panel-card mt-20" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon status-icon">
                  <el-icon><Connection /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">SYSTEM STATUS</span>
                  <h3>系统状态</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="status-list">
            <div class="status-item">
              <div class="status-left">
                <el-icon><Monitor /></el-icon>
                <span>飞控数据接收</span>
              </div>
              <el-tag type="success" size="small" effect="dark" round>正常</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><Connection /></el-icon>
                <span>WebSocket连接</span>
              </div>
              <el-tag type="success" size="small" effect="dark" round>已连接</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><Timer /></el-icon>
                <span>数据延迟</span>
              </div>
              <el-tag type="warning" size="small" effect="dark" round>~120ms</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><DataAnalysis /></el-icon>
                <span>今日数据量</span>
              </div>
              <el-tag type="info" size="small" effect="dark" round>2.3万条</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { 
  VideoCamera, BellFilled, Document, Flag,
  TrendCharts, ArrowRight, Monitor, Connection,
  Timer, DataAnalysis, VideoPlay, Position, Lightning
} from '@element-plus/icons-vue'

const props = defineProps({
  stats: { type: Array, default: () => [] },
  activeTasks: { type: Array, default: () => [] },
  recentAlerts: { type: Array, default: () => [] },
  todaySummary: { type: Object, default: () => ({}) }
})

defineEmits(['view-all-alerts', 'enter-monitor', 'select-task'])

// 告警筛选
const alertFilter = ref('all')

// 筛选后的告警
const filteredAlerts = computed(() => {
  if (alertFilter.value === 'all') return props.recentAlerts
  if (alertFilter.value === 'unread') return props.recentAlerts.filter(a => !a.isRead)
  if (alertFilter.value === 'high') return props.recentAlerts.filter(a => a.type === 'low_battery' || a.type === 'abnormal')
  return props.recentAlerts
})

// 未读数量
const unreadCount = computed(() => props.recentAlerts.filter(a => !a.isRead).length)

// 高风险数量
const highRiskCount = computed(() => props.recentAlerts.filter(a => a.type === 'low_battery' || a.type === 'abnormal').length)

const todaySummaryItems = computed(() => [
  { label: '已完成任务', value: props.todaySummary.completedTasks || 0 },
  { label: '累计飞行时长', value: props.todaySummary.totalFlightTime || '0h' },
  { label: '平均飞行高度', value: props.todaySummary.avgFlightHeight || '0m' },
  { label: '告警率', value: props.todaySummary.alertRate || '0%' }
])

// 获取告警样式类
const getAlertClass = (type) => {
  const classes = {
    low_battery: 'alert-battery',
    signal_weak: 'alert-signal',
    out_of_area: 'alert-area',
    abnormal: 'alert-abnormal'
  }
  return classes[type] || 'alert-default'
}

// 获取告警图标
const getAlertIcon = (type) => {
  const icons = {
    low_battery: 'Lightning',
    signal_weak: 'Connection',
    out_of_area: 'Position',
    abnormal: 'Warning'
  }
  return icons[type] || 'InfoFilled'
}

// 获取告警类型文本
const getAlertTypeText = (type) => {
  const texts = {
    low_battery: '低电量告警',
    signal_weak: '信号异常',
    out_of_area: '超区域告警',
    abnormal: '设备故障'
  }
  return texts[type] || '告警'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  if (time.includes('-') && time.includes(':')) {
    const parts = time.split(' ')
    if (parts.length >= 2) return parts[1].substring(0, 5)
    return time
  }
  return time
}

const getProgressColor = (progress) => {
  if (progress >= 70) return '#10b981'
  if (progress >= 30) return '#f59e0b'
  return '#ef4444'
}
</script>

<style scoped>
/* 等高布局 - 让左右两侧高度一致 */
.content-section {
  display: flex;
  flex-wrap: wrap;
}

.content-section > .el-col {
  display: flex;
  flex-direction: column;
}

/* 让卡片自适应高度 */
.flex-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.flex-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

/* 进度条样式 */
.progress-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-wrapper .el-progress {
  flex: 1;
}

.progress-text {
  font-size: 12px;
  font-weight: 500;
  color: #1e293b;
  min-width: 40px;
}

/* 系统状态样式 */
.status-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
}

.status-item:last-child {
  border-bottom: none;
}

.status-left {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #475569;
  font-size: 14px;
}

.status-left .el-icon {
  color: #3b82f6;
  font-size: 16px;
}

/* 告警统计摘要样式 */
.alert-summary {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e2e8f0;
}

.alert-summary-item {
  flex: 1;
  text-align: center;
  padding: 8px 6px;
  border-radius: 8px;
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.3s ease;
}

.alert-summary-item:hover {
  background: #f1f5f9;
  transform: translateY(-2px);
}

.alert-summary-item.active {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border: 1px solid #3b82f6;
}

.alert-summary-value {
  display: block;
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
}

.alert-summary-label {
  display: block;
  font-size: 10px;
  color: #64748b;
  margin-top: 2px;
}

/* 告警列表样式 */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 280px;
  overflow-y: auto;
}

.alert-item {
  display: flex;
  gap: 14px;
  padding: 14px;
  border-radius: 14px;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
  position: relative;
}

.alert-item:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.alert-item.unread {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-color: #fecaca;
}

/* 不同告警类型的边框 */
.alert-item.alert-battery {
  border-left: 4px solid #ef4444;
}
.alert-item.alert-signal {
  border-left: 4px solid #f59e0b;
}
.alert-item.alert-area {
  border-left: 4px solid #3b82f6;
}
.alert-item.alert-abnormal {
  border-left: 4px solid #8b5cf6;
}

/* 告警图标 */
.alert-icon-wrapper {
  position: relative;
  flex-shrink: 0;
}

.alert-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.alert-icon.alert-battery { background: #fee2e2; color: #ef4444; }
.alert-icon.alert-signal { background: #fef3c7; color: #f59e0b; }
.alert-icon.alert-area { background: #dbeafe; color: #3b82f6; }
.alert-icon.alert-abnormal { background: #f3e8ff; color: #8b5cf6; }

.alert-status-dot {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 10px;
  height: 10px;
  background: #ef4444;
  border-radius: 50%;
  border: 2px solid white;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.7); }
  70% { transform: scale(1); box-shadow: 0 0 0 6px rgba(239, 68, 68, 0); }
  100% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(239, 68, 68, 0); }
}

/* 告警内容 */
.alert-content {
  flex: 1;
  min-width: 0;
}

.alert-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.alert-type {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 20px;
  background: #f1f5f9;
  color: #475569;
}

.alert-type.alert-battery { background: #fee2e2; color: #ef4444; }
.alert-type.alert-signal { background: #fef3c7; color: #f59e0b; }
.alert-type.alert-area { background: #dbeafe; color: #3b82f6; }
.alert-type.alert-abnormal { background: #f3e8ff; color: #8b5cf6; }

.alert-time {
  font-size: 11px;
  color: #94a3b8;
}

.alert-title {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 8px;
  line-height: 1.4;
}

.alert-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alert-drone {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #64748b;
}

.alert-drone .el-icon {
  font-size: 12px;
}

/* 统计摘要网格 */
.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  padding: 8px 0;
}

.summary-item {
  text-align: center;
  padding: 16px 12px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 16px;
  transition: all 0.3s ease;
}

.summary-item:hover {
  transform: translateY(-2px);
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
}

.summary-value {
  font-size: 28px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.2;
}

.summary-label {
  font-size: 12px;
  color: #64748b;
  margin-top: 8px;
  font-weight: 500;
}

.mt-20 {
  margin-top: 20px;
}

.empty-state {
  padding: 40px 0;
}
</style>