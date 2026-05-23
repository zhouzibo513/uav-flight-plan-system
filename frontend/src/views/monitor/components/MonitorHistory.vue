<template>
  <div class="monitor-history">
    <!-- 筛选栏 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-form :inline="true" :model="filters" @submit.prevent>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item label="无人机编号">
            <el-input v-model="filters.uavCode" placeholder="请输入无人机编号" clearable style="width: 160px" />
          </el-form-item>
          <el-form-item label="计划编号">
            <el-input v-model="filters.planNo" placeholder="请输入计划编号" clearable style="width: 160px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchHistory">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="resetFilters">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 历史任务列表 -->
    <el-card class="history-list-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>历史飞行任务</span>
        </div>
      </template>
      
      <el-table :data="filteredTasks" stripe v-loading="loading" @row-click="selectTask" class="history-table">
        <el-table-column prop="planNo" label="计划编号" width="150" />
        <el-table-column prop="planName" label="任务名称" min-width="160" />
        <el-table-column prop="uavCode" label="无人机编号" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="飞行时长" width="100">
          <template #default="{ row }">
            {{ row.duration }}
          </template>
        </el-table-column>
        <el-table-column label="异常次数" width="100" align="center">
          <template #default="{ row }">
            <span :class="row.alertCount > 0 ? 'text-danger' : ''">{{ row.alertCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click.stop="playbackTask(row)">
                <el-icon><VideoPlay /></el-icon>
                <span>轨迹回放</span>
              </el-button>
              <el-button type="success" size="small" @click.stop="exportTaskData(row)">
                <el-icon><Download /></el-icon>
                <span>导出数据</span>
              </el-button>
              <el-button type="info" size="small" @click.stop="generateReport(row)">
                <el-icon><Document /></el-icon>
                <span>生成报告</span>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 轨迹回放弹窗 -->
    <el-dialog
      v-model="playbackVisible"
      title="飞行轨迹回放"
      width="900px"
      :close-on-click-modal="false"
      class="playback-dialog"
    >
      <div class="playback-container">
        <div class="playback-map" ref="playbackMapRef">
          <div class="map-placeholder">
            <el-icon :size="48"><Location /></el-icon>
            <span>轨迹回放地图区域</span>
            <p style="font-size: 12px; color: #94a3b8; margin-top: 8px;">（实际项目需接入地图API）</p>
          </div>
        </div>
        <div class="playback-controls">
          <div class="task-info">
            <div class="info-item">
              <span class="label">计划编号：</span>
              <span class="value">{{ currentTask?.planNo }}</span>
            </div>
            <div class="info-item">
              <span class="label">任务名称：</span>
              <span class="value">{{ currentTask?.planName }}</span>
            </div>
            <div class="info-item">
              <span class="label">飞行时间：</span>
              <span class="value">{{ currentTask?.startTime }} ~ {{ currentTask?.endTime }}</span>
            </div>
          </div>
          <div class="playback-slider">
            <el-slider v-model="playbackProgress" :format-tooltip="formatTooltip" @change="seekPlayback" />
            <div class="time-display">{{ currentPlaybackTime }} / {{ totalDuration }}</div>
          </div>
          <div class="playback-buttons">
            <el-button-group>
              <el-button @click="rewind">
                <el-icon><DArrowLeft /></el-icon>
              </el-button>
              <el-button :type="isPlaying ? 'primary' : 'default'" @click="togglePlayback">
                <el-icon><component :is="isPlaying ? 'VideoPause' : 'VideoPlay'" /></el-icon>
                {{ isPlaying ? '暂停' : '播放' }}
              </el-button>
              <el-button @click="forward">
                <el-icon><DArrowRight /></el-icon>
              </el-button>
              <el-button @click="speedChange">
                {{ speed }}x
              </el-button>
            </el-button-group>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 报告生成弹窗 -->
    <el-dialog
      v-model="reportVisible"
      title="生成监控报告"
      width="550px"
    >
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="报告名称">
          <el-input v-model="reportForm.name" placeholder="请输入报告名称" />
        </el-form-item>
        <el-form-item label="报告模板">
          <el-radio-group v-model="reportForm.template">
            <el-radio label="standard">标准模板</el-radio>
            <el-radio label="detailed">详细模板</el-radio>
            <el-radio label="summary">简报模板</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="包含内容">
          <el-checkbox-group v-model="reportForm.includes">
            <el-checkbox label="track">飞行轨迹图</el-checkbox>
            <el-checkbox label="chart">数据曲线图</el-checkbox>
            <el-checkbox label="alert">告警记录</el-checkbox>
            <el-checkbox label="summary">统计摘要</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" @click="generateReportSubmit">生成报告</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, RefreshLeft, Location, DArrowLeft, DArrowRight, VideoPlay, VideoPause, Download, Document } from '@element-plus/icons-vue'

const loading = ref(false)

// 筛选条件
const filters = reactive({
  dateRange: [],
  uavCode: '',
  planNo: ''
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// 原始历史任务数据
const allHistoryTasks = ref([
  { planNo: 'FP202405001', planName: '电力巡检-江宁线', uavCode: 'UAV-001', startTime: '2024-05-18 09:00:00', endTime: '2024-05-18 10:30:00', duration: '1.5h', alertCount: 2 },
  { planNo: 'FP202405002', planName: '航拍测绘-滨湖区', uavCode: 'UAV-003', startTime: '2024-05-18 10:00:00', endTime: '2024-05-18 11:45:00', duration: '1.75h', alertCount: 0 },
  { planNo: 'FP202405003', planName: '物流配送-园区线', uavCode: 'UAV-005', startTime: '2024-05-17 14:00:00', endTime: '2024-05-17 15:20:00', duration: '1.33h', alertCount: 1 },
  { planNo: 'FP202405004', planName: '农业植保-农田区', uavCode: 'UAV-002', startTime: '2024-05-17 08:30:00', endTime: '2024-05-17 10:00:00', duration: '1.5h', alertCount: 0 },
  { planNo: 'FP202405005', planName: '环境监测-湖泊区', uavCode: 'UAV-004', startTime: '2024-05-16 13:00:00', endTime: '2024-05-16 14:45:00', duration: '1.75h', alertCount: 1 },
  { planNo: 'FP202405006', planName: '电力巡检-浦口线', uavCode: 'UAV-001', startTime: '2024-05-15 09:00:00', endTime: '2024-05-15 11:00:00', duration: '2.0h', alertCount: 0 },
  { planNo: 'FP202405007', planName: '航拍测绘-玄武湖', uavCode: 'UAV-003', startTime: '2024-05-14 13:30:00', endTime: '2024-05-14 15:30:00', duration: '2.0h', alertCount: 1 },
  { planNo: 'FP202405008', planName: '物流配送-江宁线', uavCode: 'UAV-005', startTime: '2024-05-14 10:00:00', endTime: '2024-05-14 11:20:00', duration: '1.33h', alertCount: 0 }
])

// 筛选后的任务列表
const filteredTasks = ref([])

// 执行筛选
const applyFilter = () => {
  let result = [...allHistoryTasks.value]
  
  // 时间范围筛选
  if (filters.dateRange && filters.dateRange.length === 2) {
    const startDate = filters.dateRange[0]
    const endDate = filters.dateRange[1]
    result = result.filter(item => {
      const itemDate = item.startTime.split(' ')[0]
      return itemDate >= startDate && itemDate <= endDate
    })
  }
  
  // 无人机编号筛选（模糊匹配）
  if (filters.uavCode && filters.uavCode.trim()) {
    const keyword = filters.uavCode.trim().toLowerCase()
    result = result.filter(item => item.uavCode.toLowerCase().includes(keyword))
  }
  
  // 计划编号筛选（模糊匹配）
  if (filters.planNo && filters.planNo.trim()) {
    const keyword = filters.planNo.trim().toLowerCase()
    result = result.filter(item => item.planNo.toLowerCase().includes(keyword))
  }
  
  return result
}

// 加载数据
const loadHistory = () => {
  loading.value = true
  setTimeout(() => {
    const filtered = applyFilter()
    filteredTasks.value = filtered
    pagination.total = filtered.length
    pagination.pageNum = 1
    loading.value = false
  }, 300)
}

// 搜索
const searchHistory = () => {
  loadHistory()
  setTimeout(() => {
    ElMessage.success(`查询完成，共找到 ${filteredTasks.value.length} 条记录`)
  }, 350)
}

// 重置筛选条件
const resetFilters = () => {
  filters.dateRange = []
  filters.uavCode = ''
  filters.planNo = ''
  loadHistory()
  ElMessage.success('已重置筛选条件')
}

// 选择任务
const selectTask = (row) => {
  currentTask.value = row
}

// 回放相关
const playbackVisible = ref(false)
const currentTask = ref(null)
const playbackProgress = ref(0)
const isPlaying = ref(false)
const speed = ref(1)
let playbackTimer = null

// 报告相关
const reportVisible = ref(false)
const currentReportTask = ref(null)
const reportForm = reactive({
  name: '',
  template: 'standard',
  includes: ['track', 'chart', 'alert', 'summary']
})

// 计算属性
const totalDuration = '01:30:00'
const currentPlaybackTime = computed(() => {
  const totalSeconds = 90 * 60
  const currentSeconds = Math.floor(totalSeconds * playbackProgress.value / 100)
  const minutes = Math.floor(currentSeconds / 60)
  const seconds = currentSeconds % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}:00`
})

// 轨迹回放
const playbackTask = (task) => {
  currentTask.value = task
  playbackProgress.value = 0
  isPlaying.value = false
  playbackVisible.value = true
  if (playbackTimer) clearInterval(playbackTimer)
}

const togglePlayback = () => {
  isPlaying.value = !isPlaying.value
  if (isPlaying.value) {
    playbackTimer = setInterval(() => {
      if (playbackProgress.value >= 100) {
        isPlaying.value = false
        clearInterval(playbackTimer)
      } else {
        playbackProgress.value += speed.value
      }
    }, 100)
  } else {
    if (playbackTimer) clearInterval(playbackTimer)
  }
}

const rewind = () => {
  playbackProgress.value = Math.max(0, playbackProgress.value - 5)
}

const forward = () => {
  playbackProgress.value = Math.min(100, playbackProgress.value + 5)
}

const speedChange = () => {
  const speeds = [1, 2, 4, 0.5]
  const currentIndex = speeds.indexOf(speed.value)
  speed.value = speeds[(currentIndex + 1) % speeds.length]
}

const seekPlayback = (value) => {
  playbackProgress.value = value
}

const formatTooltip = (val) => {
  return `${Math.round(val)}%`
}

// 导出数据
const exportTaskData = (task) => {
  ElMessage.success(`正在导出任务 ${task.planNo} 的监控数据...`)
}

// 生成报告
const generateReport = (task) => {
  currentReportTask.value = task
  reportForm.name = `${task.planNo}_监控报告`
  reportVisible.value = true
}

const generateReportSubmit = () => {
  ElMessage.success(`报告 "${reportForm.name}" 生成中...`)
  reportVisible.value = false
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
}

const handlePageChange = (val) => {
  pagination.pageNum = val
}

// 初始化加载
loadHistory()
</script>

<style scoped>
.monitor-history {
  padding: 0;
}

.filter-card {
  border-radius: 16px;
  margin-bottom: 20px;
  border: 1px solid #e2e8f0;
}

.filter-card :deep(.el-card__body) {
  padding: 16px;
}

.history-list-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.card-header {
  font-weight: 700;
  color: #1e293b;
}

.text-danger {
  color: #ef4444;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 操作按钮样式 */
.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.action-buttons .el-button {
  padding: 6px 0;
  font-size: 12px;
  border-radius: 8px;
  transition: all 0.2s ease;
  flex: 1;
  min-width: 72px;
  justify-content: center;
}

.action-buttons .el-button .el-icon {
  margin-right: 2px;
}

.action-buttons .el-button:hover {
  transform: translateY(-1px);
}

/* 表格样式优化 */
.history-table :deep(.el-table__header th) {
  background: #f8fafc;
  color: #475569;
  font-weight: 600;
}

.history-table :deep(.el-table__row) {
  cursor: pointer;
  transition: background 0.2s;
}

.history-table :deep(.el-table__row:hover) {
  background: #f8fafc;
}

/* 轨迹回放弹窗样式 */
.playback-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.playback-map {
  height: 420px;
  background: linear-gradient(135deg, #e2e8f0 0%, #cbd5e1 100%);
  border-radius: 12px;
  overflow: hidden;
}

.map-placeholder {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #64748b;
}

.playback-controls {
  padding: 16px 20px;
  background: #f8fafc;
  border-radius: 12px;
}

.task-info {
  display: flex;
  gap: 32px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e2e8f0;
  flex-wrap: wrap;
}

.info-item .label {
  color: #64748b;
  font-size: 13px;
}

.info-item .value {
  font-weight: 500;
  color: #1e293b;
}

.playback-slider {
  margin-bottom: 16px;
}

.time-display {
  text-align: center;
  font-size: 12px;
  color: #64748b;
  margin-top: 8px;
}

.playback-buttons {
  display: flex;
  justify-content: center;
}
</style>