<template>
  <div class="risk-assessment-page">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>飞行计划风险研判</h3>
            <div class="header-stats">
              <el-tag type="danger" effect="dark" round>高风险: {{ highRiskCount }}</el-tag>
              <el-tag type="warning" effect="dark" round>时效预警: {{ timeAlertCount }}</el-tag>
              <el-tag type="info" effect="dark" round>待研判: {{ pendingCount }}</el-tag>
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
            <el-input v-model="filterForm.search" placeholder="请输入计划编号" clearable />
          </el-form-item>
          <el-form-item label="风险等级">
            <el-select v-model="filterForm.riskLevel" placeholder="全部等级" clearable>
              <el-option label="低风险" value="低风险" />
              <el-option label="中风险" value="中风险" />
              <el-option label="高风险" value="高风险" />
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

      <el-table :data="plans" stripe style="width: 100%" v-loading="loading">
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
        <el-table-column prop="height" label="高度/m" width="90" align="center" />
        <el-table-column prop="riskLevel" label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.riskTag" effect="dark" round>
              {{ row.riskLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskReason" label="风险原因" min-width="200">
          <template #default="{ row }">
            <div v-if="row.riskReason === '飞行条件良好'" class="table-cell-with-icon risk-safe">
              <el-icon><circle-check /></el-icon>
              <span>{{ row.riskReason }}</span>
            </div>
            <div v-else class="table-cell-with-icon risk-reason">
              <el-icon><warning /></el-icon>
              <span>{{ row.riskReason }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="$emit('assess', row)">
              研判
            </el-button>
            <el-button type="primary" link @click="$emit('view', row)">
              查看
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
  Document, Operation, User, Location, Warning, CircleCheck
} from '@element-plus/icons-vue'

const props = defineProps({
  plans: {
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
  highRiskCount: {
    type: Number,
    default: 0
  },
  timeAlertCount: {
    type: Number,
    default: 0
  },
  pendingCount: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['refresh', 'assess', 'view', 'search', 'reset', 'page-change'])

const currentPage = ref(1)
const pageSize = ref(10)

const filterForm = ref({
  search: '',
  riskLevel: ''
})

const handleSearch = () => {
  emit('search', {
    search: filterForm.value.search || undefined,
    riskLevel: filterForm.value.riskLevel || undefined,
    pageNum: 1,
    pageSize: pageSize.value
  })
}

const handleReset = () => {
  filterForm.value = {
    search: '',
    riskLevel: ''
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
.risk-assessment-page {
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

/* 表格单元格样式 */
.risk-reason {
  color: #ef4444;
  font-weight: 500;
}
.risk-safe {
  color: #10b981;
  font-weight: 500;
}
</style>
