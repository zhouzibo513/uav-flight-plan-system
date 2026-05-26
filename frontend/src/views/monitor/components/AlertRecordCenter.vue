<template>
  <div class="alert-record-center">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card alert-total">
          <div class="stat-icon">
            <el-icon><WarningFilled /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">总告警数</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card alert-unread">
          <div class="stat-icon">
            <el-icon><BellFilled /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">未处理</span>
            <span class="stat-value">{{ stats.pending }}</span>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card alert-processed">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">已确认</span>
            <span class="stat-value">{{ stats.confirmed }}</span>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card alert-resolved">
          <div class="stat-icon">
            <el-icon><SuccessFilled /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">已解决</span>
            <span class="stat-value">{{ stats.resolved }}</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选栏 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-form :inline="true" :model="filters" @submit.prevent>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="filters.dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
          <el-form-item label="无人机编号">
            <el-input v-model="filters.uavCode" placeholder="请输入无人机编号" clearable style="width: 160px" />
          </el-form-item>
          <el-form-item label="告警类型">
            <el-select v-model="filters.alertType" placeholder="全部类型" clearable style="width: 120px">
              <el-option label="超区域" :value="1" />
              <el-option label="超高度" :value="2" />
              <el-option label="低电量" :value="3" />
              <el-option label="信号丢失" :value="4" />
              <el-option label="故障" :value="5" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理状态">
            <el-select v-model="filters.handleStatus" placeholder="全部状态" clearable style="width: 110px">
              <el-option label="未处理" :value="0" />
              <el-option label="已确认" :value="1" />
              <el-option label="已解决" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchAlerts">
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

    <!-- 告警列表 -->
    <el-card class="alert-list-card" shadow="never">
      <el-table :data="alertList" stripe v-loading="loading" class="alert-table">
        <el-table-column prop="triggerTime" label="告警时间" width="170" />
        <el-table-column prop="planNo" label="计划编号" width="150" />
        <el-table-column prop="uavCode" label="无人机编号" width="120" />
        <el-table-column label="告警类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getAlertTagType(row.alertType)" size="small" effect="light">
              {{ getAlertTypeText(row.alertType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alertDetail" label="告警详情" min-width="200" show-overflow-tooltip />
        <el-table-column label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.handleStatus)" size="small">
              {{ getStatusText(row.handleStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resolveTime" label="处理时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">查看详情</el-button>
            <el-button
              v-if="row.handleStatus === 0"
              type="success" link size="small"
              @click="doConfirm(row)"
            >
              确认
            </el-button>
            <el-button
              v-if="row.handleStatus !== 2"
              type="warning" link size="small"
              @click="doResolve(row)"
            >
              解决
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadAlerts"
          @current-change="loadAlerts"
        />
      </div>
    </el-card>

    <!-- 告警详情弹窗 -->
    <el-dialog v-model="detailVisible" title="告警详情" width="600px" class="alert-dialog">
      <el-descriptions :column="2" border v-if="currentAlert">
        <el-descriptions-item label="告警ID">{{ currentAlert.alertId }}</el-descriptions-item>
        <el-descriptions-item label="计划编号">{{ currentAlert.planNo }}</el-descriptions-item>
        <el-descriptions-item label="无人机编号">{{ currentAlert.uavCode }}</el-descriptions-item>
        <el-descriptions-item label="告警类型">
          <el-tag :type="getAlertTagType(currentAlert.alertType)" size="small">
            {{ getAlertTypeText(currentAlert.alertType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="告警时间">{{ currentAlert.triggerTime }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusTagType(currentAlert.handleStatus)" size="small">
            {{ getStatusText(currentAlert.handleStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="告警详情" :span="2">
          <div class="alert-detail-content">{{ currentAlert.alertDetail }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="处理备注" :span="2" v-if="currentAlert.resolveRemark">
          {{ currentAlert.resolveRemark }}
        </el-descriptions-item>
        <el-descriptions-item label="处理人" v-if="currentAlert.processor">{{ currentAlert.processor }}</el-descriptions-item>
        <el-descriptions-item label="处理时间" v-if="currentAlert.resolveTime">{{ currentAlert.resolveTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="currentAlert?.handleStatus === 0" type="primary" @click="confirmFromDetail">确认告警</el-button>
        <el-button v-if="currentAlert?.handleStatus !== 2" type="warning" @click="resolveFromDetail">标记解决</el-button>
      </template>
    </el-dialog>

    <!-- 处理告警弹窗 -->
    <el-dialog v-model="processVisible" :title="processTitle" width="500px">
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="处理意见">
          <el-input
            v-model="processForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请填写处理意见或解决方案"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { WarningFilled, BellFilled, CircleCheck, SuccessFilled, Search, RefreshLeft } from '@element-plus/icons-vue'
import { getAlerts, getAlertStats, confirmAlert as confirmAlertApi, resolveAlert as resolveAlertApi } from '@/api/monitor'

const emit = defineEmits(['alert-count-update'])

const loading = ref(false)
const alertList = ref([])

// 统计数据
const stats = reactive({ total: 0, pending: 0, confirmed: 0, resolved: 0 })

// 筛选条件
const filters = reactive({
  dateRange: [],
  uavCode: '',
  alertType: null,
  handleStatus: null
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// 弹窗
const detailVisible = ref(false)
const processVisible = ref(false)
const currentAlert = ref(null)
const processTitle = ref('')
const processForm = reactive({ remark: '' })
let currentAction = ''

// 加载统计
const loadStats = async () => {
  try {
    const data = await getAlertStats()
    stats.total = data.total || 0
    stats.pending = data.pending || 0
    stats.confirmed = data.confirmed || 0
    stats.resolved = data.resolved || 0
    emit('alert-count-update', stats.pending)
  } catch {
    // ignore
  }
}

// 加载告警列表
const loadAlerts = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (filters.alertType != null) params.alertType = filters.alertType
    if (filters.handleStatus != null) params.handleStatus = filters.handleStatus
    if (filters.uavCode) params.uavCode = filters.uavCode
    if (filters.dateRange && filters.dateRange.length === 2) {
      params.startTime = filters.dateRange[0]
      params.endTime = filters.dateRange[1]
    }

    const result = await getAlerts(params)
    alertList.value = result.records || []
    pagination.total = result.total || 0
  } catch (e) {
    ElMessage.error(e.message || '加载告警失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const searchAlerts = () => {
  pagination.pageNum = 1
  loadAlerts()
  loadStats()
}

// 重置
const resetFilters = () => {
  filters.dateRange = []
  filters.uavCode = ''
  filters.alertType = null
  filters.handleStatus = null
  pagination.pageNum = 1
  loadAlerts()
}

// 类型/状态映射
const getAlertTypeText = (type) => {
  const map = { 1: '超区域', 2: '超高度', 3: '低电量', 4: '信号丢失', 5: '故障' }
  return map[type] || '未知'
}

const getAlertTagType = (type) => {
  const map = { 1: 'danger', 2: 'danger', 3: 'warning', 4: 'warning', 5: 'danger' }
  return map[type] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '未处理', 1: '已确认', 2: '已解决' }
  return map[status] ?? '未知'
}

const getStatusTagType = (status) => {
  const map = { 0: 'danger', 1: 'warning', 2: 'success' }
  return map[status] || 'info'
}

// 查看详情
const viewDetail = (row) => {
  currentAlert.value = { ...row }
  detailVisible.value = true
}

// 确认告警
const doConfirm = (row) => {
  currentAlert.value = { ...row }
  currentAction = 'confirm'
  processTitle.value = '确认告警'
  processForm.remark = ''
  processVisible.value = true
}

// 解决告警
const doResolve = (row) => {
  currentAlert.value = { ...row }
  currentAction = 'resolve'
  processTitle.value = '标记解决'
  processForm.remark = ''
  processVisible.value = true
}

const confirmFromDetail = () => {
  detailVisible.value = false
  doConfirm(currentAlert.value)
}

const resolveFromDetail = () => {
  detailVisible.value = false
  doResolve(currentAlert.value)
}

const submitProcess = async () => {
  try {
    const payload = {
      processor: '监控员',
      remark: processForm.remark || ''
    }

    if (currentAction === 'confirm') {
      await confirmAlertApi(currentAlert.value.alertId, payload)
      ElMessage.success('告警已确认')
    } else if (currentAction === 'resolve') {
      await resolveAlertApi(currentAlert.value.alertId, payload)
      ElMessage.success('告警已标记为已解决')
    }

    processVisible.value = false
    await loadAlerts()
    await loadStats()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(() => {
  loadStats()
  loadAlerts()
})
</script>

<style scoped>
.alert-record-center {
  padding: 0;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 20px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.stat-card .stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.alert-total .stat-icon { background: #dbeafe; color: #3b82f6; }
.alert-unread .stat-icon { background: #fee2e2; color: #ef4444; }
.alert-processed .stat-icon { background: #fef3c7; color: #f59e0b; }
.alert-resolved .stat-icon { background: #dcfce7; color: #10b981; }

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
  display: block;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
}

.filter-card {
  border-radius: 16px;
  margin-bottom: 20px;
  border: 1px solid #e2e8f0;
}

.filter-card :deep(.el-card__body) {
  padding: 16px;
}

.alert-list-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.alert-table :deep(.el-table__header th) {
  background: #f8fafc;
  color: #475569;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.alert-detail-content {
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
  color: #475569;
}

@media (max-width: 1080px) {
  .stats-row .el-col { margin-bottom: 12px; }
}
</style>
