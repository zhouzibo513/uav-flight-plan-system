<template>
  <div class="operation-log">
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
          <el-form-item label="操作人">
            <el-input v-model="filters.user" placeholder="请输入操作人" clearable style="width: 140px" />
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="filters.actionType" placeholder="全部类型" clearable style="width: 140px">
              <el-option label="登录" value="login" />
              <el-option label="创建计划" value="create_plan" />
              <el-option label="审批" value="approve" />
              <el-option label="用户管理" value="user_manage" />
              <el-option label="系统配置" value="config" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchLogs">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="resetFilters">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
            <el-button type="success" @click="exportLogs">
              <el-icon><Download /></el-icon>
              导出日志
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 日志列表 -->
    <el-card class="log-list-card" shadow="never">
      <el-table :data="filteredLogs" stripe v-loading="loading" class="log-table">
        <el-table-column prop="time" label="操作时间" width="170" />
        <el-table-column prop="user" label="操作人" width="120" />
        <el-table-column prop="actionType" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getActionTagType(row.actionType)" size="small" effect="light">
              {{ getActionText(row.actionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="操作内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.result === 'success' ? 'success' : 'danger'" size="small">
              {{ row.result === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="耗时(ms)" width="90" />
      </el-table>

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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, RefreshLeft, Download } from '@element-plus/icons-vue'

const loading = ref(false)

// 筛选条件
const filters = reactive({
  dateRange: [],
  user: '',
  actionType: ''
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// 所有日志数据
const allLogs = ref([
  { id: 1, time: '2024-05-19 10:30:00', user: 'admin', actionType: 'login', content: '用户登录系统', ip: '192.168.1.1', result: 'success', duration: 120 },
  { id: 2, time: '2024-05-19 10:15:00', user: 'admin', actionType: 'user_manage', content: '新增用户 operator', ip: '192.168.1.1', result: 'success', duration: 85 },
  { id: 3, time: '2024-05-19 09:30:00', user: 'operator', actionType: 'create_plan', content: '创建飞行计划 FP202405001', ip: '192.168.1.5', result: 'success', duration: 230 },
  { id: 4, time: '2024-05-19 09:00:00', user: 'approver', actionType: 'approve', content: '审批通过计划 FP202405001', ip: '192.168.1.6', result: 'success', duration: 156 },
  { id: 5, time: '2024-05-18 16:30:00', user: 'admin', actionType: 'config', content: '修改系统配置-告警阈值', ip: '192.168.1.1', result: 'success', duration: 98 },
  { id: 6, time: '2024-05-18 14:20:00', user: 'operator', actionType: 'create_plan', content: '创建飞行计划 FP202405002', ip: '192.168.1.5', result: 'failure', duration: 45 }
])

const filteredLogs = ref([])

// 操作类型映射
const getActionText = (type) => {
  const map = { login: '登录', create_plan: '创建计划', approve: '审批', user_manage: '用户管理', config: '系统配置' }
  return map[type] || type
}

const getActionTagType = (type) => {
  const map = { login: 'info', create_plan: 'primary', approve: 'success', user_manage: 'warning', config: 'info' }
  return map[type] || 'info'
}

// 执行筛选
const applyFilter = () => {
  let result = [...allLogs.value]
  
  if (filters.dateRange && filters.dateRange.length === 2) {
    const startTime = new Date(filters.dateRange[0])
    const endTime = new Date(filters.dateRange[1])
    result = result.filter(item => {
      const itemTime = new Date(item.time)
      return itemTime >= startTime && itemTime <= endTime
    })
  }
  
  if (filters.user) {
    result = result.filter(item => item.user.includes(filters.user))
  }
  
  if (filters.actionType) {
    result = result.filter(item => item.actionType === filters.actionType)
  }
  
  return result
}

// 加载数据
const loadLogs = () => {
  loading.value = true
  setTimeout(() => {
    const filtered = applyFilter()
    filteredLogs.value = filtered
    pagination.total = filtered.length
    loading.value = false
  }, 300)
}

// 搜索
const searchLogs = () => {
  loadLogs()
  ElMessage.success(`查询完成，共找到 ${filteredLogs.value.length} 条记录`)
}

// 重置筛选
const resetFilters = () => {
  filters.dateRange = []
  filters.user = ''
  filters.actionType = ''
  loadLogs()
  ElMessage.success('已重置筛选条件')
}

// 导出日志
const exportLogs = () => {
  if (filteredLogs.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  ElMessage.success(`正在导出 ${filteredLogs.value.length} 条日志记录...`)
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
}

const handlePageChange = (val) => {
  pagination.pageNum = val
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.operation-log {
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

.log-list-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.log-table :deep(.el-table__header th) {
  background: #f8fafc;
  color: #475569;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>