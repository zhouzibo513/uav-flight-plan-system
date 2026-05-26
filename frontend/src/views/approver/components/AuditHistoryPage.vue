<template>
  <div class="audit-history-page">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>审批记录</h3>
            <div class="header-stats">
              <el-tag type="success" effect="dark" round>已通过: {{ passedCount }}</el-tag>
              <el-tag type="danger" effect="dark" round>已驳回: {{ rejectedCount }}</el-tag>
              <el-tag type="warning" effect="dark" round>已退回: {{ returnedCount }}</el-tag>
            </div>
          </div>
          <el-button type="primary" @click="handleRefresh">
            <el-icon><refresh /></el-icon>
            刷新列表
          </el-button>
        </div>
      </template>

      <!-- 筛选工具栏 -->
      <div class="filter-toolbar">
        <el-form :inline="true" :model="filterForm" class="filter-form">
          <el-form-item label="搜索">
            <el-input v-model="filterForm.search" placeholder="计划编号/提交人/区域" clearable />
          </el-form-item>
          <el-form-item label="审批结果">
            <el-select v-model="filterForm.result" placeholder="全部结果" clearable>
              <el-option label="已通过" value="已通过" />
              <el-option label="已驳回" value="已驳回" />
              <el-option label="已退回" value="已退回" />
            </el-select>
          </el-form-item>
          <el-form-item class="button-group">
            <el-button type="primary" @click="handleSearch">
              <el-icon><search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="records" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="code" label="计划编号" width="150">
          <template #default="{ row }">
            <div class="table-cell-with-icon">
              <el-icon><tickets /></el-icon>
              <span>{{ row.code }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="计划名称">
          <template #default="{ row }">
            <div class="table-cell-with-icon">
              <el-icon><document /></el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="任务类型" width="120">
          <template #default="{ row }">
            <div class="table-cell-with-icon">
              <el-icon><operation /></el-icon>
              <span>{{ row.type }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="submitter" label="提交人" width="100">
          <template #default="{ row }">
            <div class="table-cell-with-icon">
              <el-icon><user /></el-icon>
              <span>{{ row.submitter }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="area" label="飞行区域">
          <template #default="{ row }">
            <div class="table-cell-with-icon">
              <el-icon><location /></el-icon>
              <span>{{ row.area }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="auditTime" label="审批时间" width="160">
          <template #default="{ row }">
            <div class="table-cell-with-icon">
              <el-icon><clock /></el-icon>
              <span>{{ row.auditTime }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="审批结果" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.resultTag" effect="dark" round>
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="审批意见" min-width="200">
          <template #default="{ row }">
            <div class="table-cell-with-icon">
              <el-icon><chat-line-square /></el-icon>
              <span>{{ row.remark }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="60" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="$emit('detail', row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        class="pagination"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { 
  Refresh, Search, Tickets, 
  Document, Operation, User, Location, Clock, ChatLineSquare 
} from '@element-plus/icons-vue'

const props = defineProps({
  records: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  total: {
    type: Number,
    default: 0
  },
  passedCount: {
    type: Number,
    default: 0
  },
  rejectedCount: {
    type: Number,
    default: 0
  },
  returnedCount: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['refresh', 'view', 'detail', 'search', 'reset', 'page-change'])

const currentPage = ref(1)
const pageSize = ref(10)

const filterForm = ref({
  search: '',
  result: ''
})

const handleSearch = () => {
  emit('search', {
    search: filterForm.value.search || undefined,
    result: filterForm.value.result || undefined,
    pageNum: 1,
    pageSize: pageSize.value
  })
}

const handleReset = () => {
  filterForm.value = {
    search: '',
    result: ''
  }
  emit('reset')
}

const handleSizeChange = (val) => {
  pageSize.value = val
  emit('page-change', { pageNum: 1, pageSize: val })
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  emit('page-change', { pageNum: val, pageSize: pageSize.value })
}
</script>

<style scoped>
.audit-history-page {
  max-width: 1400px;
  margin: 0 auto;
}

.table-card {
  border-radius: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.header-stats {
  display: flex;
  gap: 8px;
}

.filter-toolbar {
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  margin-bottom: 16px;
}

.filter-form {
  margin: 0;
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: 12px;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.filter-form :deep(.el-form-item__label) {
  white-space: nowrap;
}

.filter-form :deep(.el-input),
.filter-form :deep(.el-select) {
  width: 180px;
}

/* 按钮组样式 */
.button-group :deep(.el-button + .el-button) {
  margin-left: 8px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
