<template>
  <div class="operation-log">
    <!-- 筛选栏 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-form :inline="true" :model="filters" @submit.prevent>
          <el-form-item label="操作人">
            <el-input v-model="filters.username" placeholder="请输入用户名" clearable style="width: 140px" @clear="searchLogs" />
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="filters.operation" placeholder="全部类型" clearable style="width: 160px" @clear="searchLogs">
              <el-option label="用户冻结" value="USER_FREEZE" />
              <el-option label="系统配置更新" value="SYSTEM_CONFIG_UPDATE" />
              <el-option label="缓存清理" value="CACHE_CLEAR" />
              <el-option label="数据备份" value="DATA_BACKUP" />
              <el-option label="数据恢复" value="DATA_RESTORE" />
              <el-option label="创建禁飞区" value="NOFLYZONE_CREATE" />
              <el-option label="更新禁飞区" value="NOFLYZONE_UPDATE" />
              <el-option label="删除禁飞区" value="NOFLYZONE_DELETE" />
              <el-option label="导入禁飞区" value="NOFLYZONE_IMPORT" />
              <el-option label="用户资料修改" value="USER_UPDATE_PROFILE" />
              <el-option label="角色分配" value="ROLE_ASSIGN" />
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
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 日志列表 -->
    <el-card class="log-list-card" shadow="never">
      <el-table :data="logList" stripe v-loading="loading" class="log-table">
        <el-table-column prop="createTime" label="操作时间" width="170" />
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="operation" label="操作类型" width="130">
          <template #default="{ row }">
            <el-tag :type="getActionTagType(row.operation)" size="small" effect="light">
              {{ getActionText(row.operation) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作内容" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            {{ getActionText(row.operation) }}{{ row.params ? ' - ' + row.params : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.result === 'SUCCESS' ? 'success' : 'danger'" size="small">
              {{ row.result === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="durationMs" label="耗时(ms)" width="90" />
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
import { Search, RefreshLeft } from '@element-plus/icons-vue'
import { getOperationLogList } from '@/api/admin'

const loading = ref(false)

// 筛选条件
const filters = reactive({
  username: '',
  operation: ''
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

const logList = ref([])

// 操作类型映射
const getActionText = (type) => {
  const map = {
    USER_FREEZE: '用户冻结',
    SYSTEM_CONFIG_UPDATE: '系统配置更新',
    CACHE_CLEAR: '缓存清理',
    DATA_BACKUP: '数据备份',
    DATA_RESTORE: '数据恢复',
    NOFLYZONE_CREATE: '创建禁飞区',
    NOFLYZONE_UPDATE: '更新禁飞区',
    NOFLYZONE_DELETE: '删除禁飞区',
    NOFLYZONE_IMPORT: '导入禁飞区',
    USER_UPDATE_PROFILE: '用户资料修改',
    ROLE_ASSIGN: '角色分配'
  }
  return map[type] || type
}

const getActionTagType = (type) => {
  const map = {
    USER_FREEZE: 'warning',
    SYSTEM_CONFIG_UPDATE: 'info',
    CACHE_CLEAR: 'info',
    DATA_BACKUP: 'primary',
    DATA_RESTORE: 'danger',
    NOFLYZONE_CREATE: 'success',
    NOFLYZONE_UPDATE: 'warning',
    NOFLYZONE_DELETE: 'danger',
    NOFLYZONE_IMPORT: 'success',
    USER_UPDATE_PROFILE: 'info',
    ROLE_ASSIGN: 'warning'
  }
  return map[type] || 'info'
}

// 加载日志
const loadLogs = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (filters.operation) params.operation = filters.operation
    if (filters.username) params.username = filters.username

    const data = await getOperationLogList(params)
    if (data) {
      logList.value = data.records || []
      pagination.total = data.total || 0
    } else {
      logList.value = []
      pagination.total = 0
    }
  } catch (e) {
    ElMessage.error(e.message || '加载操作日志失败')
    logList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 搜索
const searchLogs = () => {
  pagination.pageNum = 1
  loadLogs()
}

// 重置筛选
const resetFilters = () => {
  filters.operation = ''
  filters.username = ''
  pagination.pageNum = 1
  loadLogs()
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.pageNum = 1
  loadLogs()
}

const handlePageChange = (val) => {
  pagination.pageNum = val
  loadLogs()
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
