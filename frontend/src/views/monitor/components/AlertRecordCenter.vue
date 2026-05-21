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
            <span class="stat-value">{{ totalAlerts }}</span>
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
            <span class="stat-value">{{ unprocessedCount }}</span>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card alert-processed">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">已处理</span>
            <span class="stat-value">{{ processedCount }}</span>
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
            <span class="stat-value">{{ resolvedCount }}</span>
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
            <el-select v-model="filters.alertType" placeholder="全部类型" clearable style="width: 140px">
              <el-option label="超区域" value="out_of_area" />
              <el-option label="超高度" value="over_height" />
              <el-option label="低电量" value="low_battery" />
              <el-option label="信号丢失" value="signal_loss" />
              <el-option label="故障" value="abnormal" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理状态">
            <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="未处理" value="pending" />
              <el-option label="已确认" value="confirmed" />
              <el-option label="已解决" value="resolved" />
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
            <el-button type="success" @click="exportAlerts">
              <el-icon><Download /></el-icon>
              导出告警记录
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 告警列表 -->
    <el-card class="alert-list-card" shadow="never">
      <el-table :data="filteredAlertList" stripe v-loading="loading" class="alert-table">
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
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="processedTime" label="处理时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">查看详情</el-button>
            <el-button 
              v-if="row.status === 'pending'" 
              type="success" link size="small" 
              @click="confirmAlert(row)"
            >
              确认
            </el-button>
            <el-button 
              v-if="row.status !== 'resolved'" 
              type="warning" link size="small" 
              @click="resolveAlert(row)"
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
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 告警详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="告警详情"
      width="600px"
      class="alert-dialog"
    >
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
          <el-tag :type="getStatusTagType(currentAlert.status)" size="small">
            {{ getStatusText(currentAlert.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="告警详情" :span="2">
          <div class="alert-detail-content">{{ currentAlert.alertDetail }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="处理意见" :span="2" v-if="currentAlert.resolveRemark">
          {{ currentAlert.resolveRemark }}
        </el-descriptions-item>
        <el-descriptions-item label="处理人" v-if="currentAlert.processor">{{ currentAlert.processor }}</el-descriptions-item>
        <el-descriptions-item label="处理时间" v-if="currentAlert.processedTime">{{ currentAlert.processedTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="currentAlert?.status === 'pending'" type="primary" @click="confirmFromDetail">确认告警</el-button>
        <el-button v-if="currentAlert?.status !== 'resolved'" type="warning" @click="resolveFromDetail">标记解决</el-button>
      </template>
    </el-dialog>

    <!-- 处理告警弹窗 -->
    <el-dialog
      v-model="processVisible"
      :title="processTitle"
      width="500px"
    >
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { WarningFilled, BellFilled, CircleCheck, SuccessFilled, Search, RefreshLeft, Download } from '@element-plus/icons-vue'

const emit = defineEmits(['alert-count-update'])

// 数据
const loading = ref(false)

// 原始数据源
const allAlerts = ref([])

// 筛选后的数据
const filteredAlertList = ref([])

// 统计数据
const totalAlerts = ref(156)
const unprocessedCount = ref(5)
const processedCount = ref(89)
const resolvedCount = ref(62)

// 筛选条件
const filters = reactive({
  dateRange: [],
  uavCode: '',
  alertType: '',
  status: ''
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// 弹窗控制
const detailVisible = ref(false)
const processVisible = ref(false)
const currentAlert = ref(null)
const processTitle = ref('')
const processForm = reactive({ remark: '' })
let currentAction = ''

// 模拟原始数据
const mockAlertData = [
  { alertId: 1, planNo: 'FP202405001', uavCode: 'UAV-001', alertType: 'low_battery', alertDetail: '无人机电量低于20%，请及时返航', triggerTime: '2024-05-19 14:32:00', status: 'pending', processedTime: null },
  { alertId: 2, planNo: 'FP202405002', uavCode: 'UAV-003', alertType: 'signal_loss', alertDetail: '无人机信号丢失，已持续30秒', triggerTime: '2024-05-19 14:15:00', status: 'confirmed', processedTime: '2024-05-19 14:20:00', processor: '王监控', resolveRemark: '已确认信号异常，正在排查' },
  { alertId: 3, planNo: 'FP202405003', uavCode: 'UAV-005', alertType: 'out_of_area', alertDetail: '无人机超出规划飞行区域', triggerTime: '2024-05-19 13:50:00', status: 'resolved', processedTime: '2024-05-19 14:00:00', processor: '王监控', resolveRemark: '已通知操作员调整航线' },
  { alertId: 4, planNo: 'FP202405001', uavCode: 'UAV-002', alertType: 'over_height', alertDetail: '飞行高度超过限高120米', triggerTime: '2024-05-19 11:20:00', status: 'resolved', processedTime: '2024-05-19 11:35:00', processor: '李监控', resolveRemark: '已调整飞行高度' },
  { alertId: 5, planNo: 'FP202405004', uavCode: 'UAV-004', alertType: 'abnormal', alertDetail: '无人机姿态异常，疑似故障', triggerTime: '2024-05-19 10:05:00', status: 'pending', processedTime: null },
  { alertId: 6, planNo: 'FP202405005', uavCode: 'UAV-006', alertType: 'low_battery', alertDetail: '无人机电量低于15%，请及时返航', triggerTime: '2024-05-18 16:20:00', status: 'resolved', processedTime: '2024-05-18 16:35:00', processor: '王监控', resolveRemark: '已通知返航' }
]

// 执行筛选
const applyFilter = () => {
  let result = [...allAlerts.value]
  
  // 时间范围筛选
  if (filters.dateRange && filters.dateRange.length === 2) {
    const startTime = new Date(filters.dateRange[0])
    const endTime = new Date(filters.dateRange[1])
    result = result.filter(item => {
      const itemTime = new Date(item.triggerTime)
      return itemTime >= startTime && itemTime <= endTime
    })
  }
  
  // 无人机编号筛选（模糊匹配）
  if (filters.uavCode && filters.uavCode.trim()) {
    const keyword = filters.uavCode.trim().toLowerCase()
    result = result.filter(item => item.uavCode.toLowerCase().includes(keyword))
  }
  
  // 告警类型筛选
  if (filters.alertType) {
    result = result.filter(item => item.alertType === filters.alertType)
  }
  
  // 处理状态筛选
  if (filters.status) {
    result = result.filter(item => item.status === filters.status)
  }
  
  return result
}

// 更新统计数据
const updateStats = (data) => {
  totalAlerts.value = data.length
  unprocessedCount.value = data.filter(item => item.status === 'pending').length
  processedCount.value = data.filter(item => item.status === 'confirmed').length
  resolvedCount.value = data.filter(item => item.status === 'resolved').length
}

// 加载数据
const loadAlerts = () => {
  loading.value = true
  setTimeout(() => {
    // 应用筛选条件
    const filtered = applyFilter()
    filteredAlertList.value = filtered
    pagination.total = filtered.length
    
    // 更新统计数据（基于筛选后的数据）
    updateStats(filtered)
    
    loading.value = false
  }, 300)
}

// 搜索（前端筛选）
const searchAlerts = () => {
  loadAlerts()
  ElMessage.success(`查询完成，共找到 ${filteredAlertList.value.length} 条记录`)
}

// 重置筛选条件
const resetFilters = () => {
  filters.dateRange = []
  filters.uavCode = ''
  filters.alertType = ''
  filters.status = ''
  loadAlerts()
  ElMessage.success('已重置筛选条件')
}

// 导出
const exportAlerts = () => {
  if (filteredAlertList.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  ElMessage.success(`正在导出 ${filteredAlertList.value.length} 条告警记录...`)
}

// 告警类型映射
const getAlertTypeText = (type) => {
  const map = {
    out_of_area: '超区域',
    over_height: '超高度',
    low_battery: '低电量',
    signal_loss: '信号丢失',
    abnormal: '故障'
  }
  return map[type] || type
}

const getAlertTagType = (type) => {
  const map = {
    out_of_area: 'danger',
    over_height: 'danger',
    low_battery: 'warning',
    signal_loss: 'warning',
    abnormal: 'danger'
  }
  return map[type] || 'info'
}

const getStatusText = (status) => {
  const map = { pending: '未处理', confirmed: '已确认', resolved: '已解决' }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = { pending: 'danger', confirmed: 'warning', resolved: 'success' }
  return map[status] || 'info'
}

// 查看详情
const viewDetail = (row) => {
  currentAlert.value = row
  detailVisible.value = true
}

// 确认告警
const confirmAlert = (row) => {
  currentAlert.value = row
  currentAction = 'confirm'
  processTitle.value = '确认告警'
  processForm.remark = ''
  processVisible.value = true
}

// 解决告警
const resolveAlert = (row) => {
  currentAlert.value = row
  currentAction = 'resolve'
  processTitle.value = '标记解决'
  processForm.remark = ''
  processVisible.value = true
}

const confirmFromDetail = () => {
  detailVisible.value = false
  confirmAlert(currentAlert.value)
}

const resolveFromDetail = () => {
  detailVisible.value = false
  resolveAlert(currentAlert.value)
}

const submitProcess = () => {
  if (currentAction === 'confirm') {
    // 更新当前告警状态
    currentAlert.value.status = 'confirmed'
    currentAlert.value.processedTime = new Date().toLocaleString()
    currentAlert.value.processor = '王监控'
    
    // 更新原始数据中的对应项
    const index = allAlerts.value.findIndex(item => item.alertId === currentAlert.value.alertId)
    if (index !== -1) {
      allAlerts.value[index] = { ...currentAlert.value }
    }
    
    ElMessage.success('告警已确认')
  } else if (currentAction === 'resolve') {
    currentAlert.value.status = 'resolved'
    currentAlert.value.processedTime = new Date().toLocaleString()
    currentAlert.value.processor = '王监控'
    currentAlert.value.resolveRemark = processForm.remark
    
    // 更新原始数据中的对应项
    const index = allAlerts.value.findIndex(item => item.alertId === currentAlert.value.alertId)
    if (index !== -1) {
      allAlerts.value[index] = { ...currentAlert.value }
    }
    
    ElMessage.success('告警已标记为解决')
  }
  
  // 重新加载数据以更新列表
  loadAlerts()
  processVisible.value = false
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.pageNum = 1
  // 前端分页不需要重新加载数据，由 el-table 自动处理
}

const handlePageChange = (val) => {
  pagination.pageNum = val
  // 前端分页不需要重新加载数据，由 el-table 自动处理
}

onMounted(() => {
  // 初始化原始数据
  allAlerts.value = [...mockAlertData]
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
</style>