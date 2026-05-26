<template>
  <div class="flight-manage-page">
    <!-- Hero 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="8">
        <div class="hero-stat pending">
          <div class="hero-stat-icon">
            <el-icon :size="28"><Clock /></el-icon>
          </div>
          <div class="hero-stat-body">
            <span class="hero-stat-value">{{ approvedPlans.length }}</span>
            <span class="hero-stat-label">待起飞计划</span>
          </div>
          <div class="hero-stat-badge">等待执行</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="hero-stat flying">
          <div class="hero-stat-icon">
            <el-icon :size="28"><Promotion /></el-icon>
          </div>
          <div class="hero-stat-body">
            <span class="hero-stat-value">{{ activeFlights.length }}</span>
            <span class="hero-stat-label">飞行中</span>
          </div>
          <div class="hero-stat-badge live">
            <span class="pulse-dot"></span>
            实时
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="hero-stat done">
          <div class="hero-stat-icon">
            <el-icon :size="28"><CircleCheck /></el-icon>
          </div>
          <div class="hero-stat-body">
            <span class="hero-stat-value">{{ completedPlans.length }}</span>
            <span class="hero-stat-label">已完成</span>
          </div>
          <div class="hero-stat-badge">全部完成</div>
        </div>
      </el-col>
    </el-row>

    <!-- 标签页 -->
    <el-card class="tabs-card" shadow="never">
      <el-tabs v-model="activeTab" class="flight-tabs">
        <el-tab-pane name="approved">
          <template #label>
            <span class="tab-label">
              <el-icon><Clock /></el-icon>
              待起飞计划
              <el-tag size="small" type="info" effect="plain" round>{{ approvedPlans.length }}</el-tag>
            </span>
          </template>
          <el-table :data="approvedPlans" stripe v-loading="loading.approved" class="flight-table" empty-text="暂无待起飞计划">
            <el-table-column prop="planNo" label="计划编号" width="160">
              <template #default="{ row }">
                <span class="plan-no">{{ row.planNo }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="planName" label="任务名称" min-width="180">
              <template #default="{ row }">
                <div class="cell-with-icon">
                  <el-icon><Document /></el-icon>
                  <span>{{ row.planName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="uavCode" label="无人机" width="120">
              <template #default="{ row }">
                <el-tag effect="light" round size="small">{{ row.uavCode }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="taskTypeName" label="任务类型" width="90">
              <template #default="{ row }">
                <span :class="['type-tag', getTaskClass(row.taskTypeName)]">{{ row.taskTypeName }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="flightHeight" label="高度(m)" width="100">
              <template #default="{ row }">
                <span class="height-cell">📏 {{ row.flightHeight }}m</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170" />
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" round @click="handleTakeoff(row)" :loading="takingOff === row.planId" class="btn-takeoff">
                  <el-icon><Promotion /></el-icon>
                  起飞
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane name="active">
          <template #label>
            <span class="tab-label">
              <el-icon><VideoCamera /></el-icon>
              飞行中
              <el-tag size="small" type="success" effect="plain" round>{{ activeFlights.length }}</el-tag>
            </span>
          </template>
          <el-table :data="activeFlights" stripe v-loading="loading.active" class="flight-table" empty-text="暂无飞行中的任务">
            <el-table-column prop="planNo" label="计划编号" width="160">
              <template #default="{ row }">
                <span class="plan-no active">{{ row.planNo }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="planName" label="任务名称" min-width="180">
              <template #default="{ row }">
                <div class="cell-with-icon">
                  <el-icon><Flag /></el-icon>
                  <span>{{ row.planName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="uavCode" label="无人机" width="120">
              <template #default="{ row }">
                <el-tag effect="dark" type="success" round size="small">{{ row.uavCode }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="flightHeight" label="高度(m)" width="100">
              <template #default="{ row }">
                <span class="height-cell">📏 {{ row.flightHeight }}m</span>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="起飞时间" width="170" />
            <el-table-column label="状态" width="90">
              <template #default>
                <el-tag type="success" effect="dark" size="small" round>
                  <el-icon><VideoPlay /></el-icon>
                  飞行中
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" size="small" round @click="handleLand(row)" :loading="landing === row.planId" class="btn-land">
                  <el-icon><VideoPause /></el-icon>
                  降落
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getApprovedPlans, getActiveFlights, getCompletedPlans, takeoff, land } from '@/api/monitor'
import { Clock, Promotion, CircleCheck, VideoCamera, VideoPlay, VideoPause, Document, Flag } from '@element-plus/icons-vue'

const activeTab = ref('approved')
const approvedPlans = ref([])
const activeFlights = ref([])
const completedPlans = ref([])
const takingOff = ref(null)
const landing = ref(null)

const loading = reactive({
  approved: false,
  active: false,
  completed: false
})

let refreshTimer = null

const getTaskClass = (name) => {
  const map = { '测绘': 'survey', '巡检': 'patrol', '物流': 'logistics', '其他': 'other' }
  return map[name] || 'other'
}

const fetchApprovedPlans = async () => {
  loading.approved = true
  try { approvedPlans.value = await getApprovedPlans() || [] } catch (e) { console.error(e) } finally { loading.approved = false }
}

const fetchActiveFlights = async () => {
  loading.active = true
  try { activeFlights.value = await getActiveFlights() || [] } catch (e) { console.error(e) } finally { loading.active = false }
}

const fetchCompletedPlans = async () => {
  loading.completed = true
  try { completedPlans.value = await getCompletedPlans() || [] } catch (e) { console.error(e) } finally { loading.completed = false }
}

const handleTakeoff = async (plan) => {
  try {
    await ElMessageBox.confirm(
      `确定要起飞「${plan.planName}」(无人机: ${plan.uavCode}) 吗？`,
      '🚀 起飞确认',
      { confirmButtonText: '确认起飞', cancelButtonText: '取消', type: 'info' }
    )
  } catch { return }

  takingOff.value = plan.planId
  try {
    await takeoff(plan.planId)
    ElMessage.success(`🚀 ${plan.uavCode} 已起飞！`)
    await Promise.all([fetchApprovedPlans(), fetchActiveFlights()])
  } catch (e) {
    ElMessage.error('起飞失败: ' + (e.message || '未知错误'))
  } finally { takingOff.value = null }
}

const handleLand = async (plan) => {
  try {
    await ElMessageBox.confirm(
      `确定要降落「${plan.planName}」(无人机: ${plan.uavCode}) 吗？`,
      '🛬 降落确认',
      { confirmButtonText: '确认降落', cancelButtonText: '取消', type: 'warning' }
    )
  } catch { return }

  landing.value = plan.planId
  try {
    await land(plan.planId)
    ElMessage.success(`🛬 ${plan.uavCode} 已降落！`)
    await Promise.all([fetchActiveFlights(), fetchApprovedPlans(), fetchCompletedPlans()])
  } catch (e) {
    ElMessage.error('降落失败: ' + (e.message || '未知错误'))
  } finally { landing.value = null }
}

onMounted(() => {
  fetchApprovedPlans()
  fetchActiveFlights()
  fetchCompletedPlans()
  refreshTimer = setInterval(fetchActiveFlights, 5000)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<style scoped>
.flight-manage-page {
  padding: 0;
  max-width: 1200px;
  margin: 0 auto;
}

/* ===== 三张统计卡片 ===== */
.stat-cards {
  margin-bottom: 24px;
}

.hero-stat {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px 24px;
  border-radius: 20px;
  background: #fff;
  border: 1px solid #e2e8f0;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.hero-stat:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 32px rgba(15, 23, 42, 0.1);
}

.hero-stat::before {
  content: '';
  position: absolute;
  top: -24px;
  right: -24px;
  width: 96px;
  height: 96px;
  border-radius: 50%;
  opacity: 0.08;
}

.hero-stat.pending::before { background: #3b82f6; }
.hero-stat.flying::before { background: #10b981; }
.hero-stat.done::before { background: #8b5cf6; }

.hero-stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.hero-stat.pending .hero-stat-icon { background: #eff6ff; color: #3b82f6; }
.hero-stat.flying .hero-stat-icon { background: #ecfdf5; color: #10b981; }
.hero-stat.done .hero-stat-icon { background: #f5f3ff; color: #8b5cf6; }

.hero-stat-body {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
}

.hero-stat-value {
  font-size: 34px;
  font-weight: 800;
  line-height: 1;
}

.hero-stat.pending .hero-stat-value { color: #2563eb; }
.hero-stat.flying .hero-stat-value { color: #059669; }
.hero-stat.done .hero-stat-value { color: #7c3aed; }

.hero-stat-label {
  font-size: 13px;
  color: #64748b;
}

.hero-stat-badge {
  font-size: 11px;
  padding: 4px 12px;
  border-radius: 20px;
  font-weight: 600;
  white-space: nowrap;
}

.hero-stat.pending .hero-stat-badge { background: #eff6ff; color: #3b82f6; }
.hero-stat.flying .hero-stat-badge { background: #ecfdf5; color: #059669; }
.hero-stat.done .hero-stat-badge { background: #f5f3ff; color: #7c3aed; }

.hero-stat-badge.live {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pulse-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.4; transform: scale(0.75); }
  100% { opacity: 1; transform: scale(1); }
}

/* ===== 标签页卡片 ===== */
.tabs-card {
  border-radius: 20px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.04);
}

.tabs-card :deep(.el-card__body) {
  padding: 16px 24px 24px;
}

.flight-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}

.tab-label {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

/* ===== 表格 ===== */
.flight-table :deep(.el-table__header th) {
  background: #f8fafc;
  color: #475569;
  font-weight: 600;
  font-size: 13px;
  border-bottom: 2px solid #e2e8f0;
}

.flight-table :deep(.el-table__body tr:hover > td) {
  background: #f0f9ff;
}

.plan-no {
  font-family: 'JetBrains Mono', 'Cascadia Code', monospace;
  font-size: 13px;
  color: #3b82f6;
  letter-spacing: 0.5px;
}

.plan-no.active {
  color: #059669;
}

.cell-with-icon {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1e293b;
}

.cell-with-icon .el-icon {
  color: #94a3b8;
  font-size: 16px;
}

.height-cell {
  color: #64748b;
  font-size: 13px;
}

/* 任务类型标签 */
.type-tag {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 12px;
  font-weight: 500;
}

.type-tag.survey { background: #dbeafe; color: #1d4ed8; }
.type-tag.patrol { background: #fef3c7; color: #b45309; }
.type-tag.logistics { background: #dcfce7; color: #166534; }
.type-tag.other { background: #f1f5f9; color: #475569; }

/* 按钮 */
.btn-takeoff {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  border: none;
}

.btn-takeoff:hover {
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
}

.btn-land {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  border: none;
}

.btn-land:hover {
  background: linear-gradient(135deg, #dc2626, #b91c1c);
}

@media (max-width: 960px) {
  .stat-cards .el-col {
    margin-bottom: 12px;
  }

  .hero-stat {
    padding: 16px;
  }

  .hero-stat-value {
    font-size: 26px;
  }
}
</style>
