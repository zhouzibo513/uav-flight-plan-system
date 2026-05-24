<template>
  <div class="flow-tracking-page">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>审批流程跟踪</h3>
            <div class="header-stats">
              <el-tag type="warning" effect="dark" round>待处理: {{ pendingCount }}</el-tag>
              <el-tag type="success" effect="dark" round>已完成: {{ completedCount }}</el-tag>
              <el-tag type="info" effect="dark" round>总计: {{ totalCount }}</el-tag>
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
            <el-input v-model="filterForm.search" placeholder="计划编号/名称/提交人" clearable />
          </el-form-item>
          <el-form-item label="流程状态">
            <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
              <el-option label="待审批" value="待审批" />
              <el-option label="审批中" value="审批中" />
              <el-option label="已通过" value="已通过" />
              <el-option label="已驳回" value="已驳回" />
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

      <div class="content-wrapper">
        <!-- 左侧：计划列表 -->
        <div class="plans-list">
          <el-table :data="plans" stripe style="width: 100%" v-loading="loading" @row-click="handleSelectPlan">
            <el-table-column prop="code" label="计划编号" width="150">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><tickets /></el-icon>
                  <span>{{ row.code }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="计划名称" min-width="150">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><document /></el-icon>
                  <span>{{ row.name }}</span>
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
            <el-table-column prop="status" label="当前状态" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="row.statusTag" effect="dark" round>
                  {{ row.status }}
                </el-tag>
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
        </div>

        <!-- 右侧：流程时间线 -->
        <div class="timeline-panel">
          <div class="timeline-header">
            <h4>审批流程时间线</h4>
            <el-tag v-if="selectedPlan" :type="selectedPlan.statusTag" effect="dark" round>
              {{ selectedPlan.status }}
            </el-tag>
          </div>
          
          <div class="timeline-content" v-if="selectedPlan">
            <div class="plan-info">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="计划编号">{{ selectedPlan.code }}</el-descriptions-item>
                <el-descriptions-item label="计划名称">{{ selectedPlan.name }}</el-descriptions-item>
                <el-descriptions-item label="提交人">{{ selectedPlan.submitter }}</el-descriptions-item>
              </el-descriptions>
            </div>
            
            <el-timeline class="timeline">
              <el-timeline-item
                v-for="(step, index) in displayTimeline"
                :key="index"
                :timestamp="step.time"
                placement="top"
                :type="step.type"
                :color="step.color"
                :hollow="step.hollow"
              >
                <div class="timeline-step">
                  <h5>{{ step.title }}</h5>
                  <p>{{ step.description }}</p>
                  <el-tag v-if="step.status" :type="step.statusTag" size="small" effect="plain">
                    {{ step.status }}
                  </el-tag>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>

          <el-empty v-else description="请选择左侧计划查看审批流程" :image-size="120" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Refresh, Search, Tickets, 
  Document, User 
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
  pendingCount: {
    type: Number,
    default: 0
  },
  completedCount: {
    type: Number,
    default: 0
  },
  totalCount: {
    type: Number,
    default: 0
  },
  timeline: {
    type: Array,
    default: () => []
  }
})

const displayTimeline = computed(() => {
  return props.timeline.length > 0 ? props.timeline : (selectedPlan.value?.timeline || [])
})

const emit = defineEmits(['refresh', 'search', 'reset', 'page-change', 'select-plan'])

const currentPage = ref(1)
const pageSize = ref(10)
const selectedPlan = ref(null)

const filterForm = ref({
  search: '',
  status: ''
})

const handleSearch = () => {
  emit('search', {
    search: filterForm.value.search || undefined,
    status: filterForm.value.status || undefined,
    pageNum: 1,
    pageSize: pageSize.value
  })
}

const handleReset = () => {
  filterForm.value = {
    search: '',
    status: ''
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

const handleSelectPlan = (row) => {
  selectedPlan.value = row
  emit('select-plan', row)
}
</script>

<style scoped>
.flow-tracking-page {
  max-width: 1600px;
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

.content-wrapper {
  display: flex;
  gap: 20px;
  margin-top: 16px;
}

.plans-list {
  flex: 1;
  min-width: 0;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.timeline-panel {
  width: 500px;
  flex-shrink: 0;
  background: #fafbfc;
  border-radius: 12px;
  padding: 20px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e5e7eb;
}

.timeline-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.plan-info {
  margin-bottom: 24px;
}

.timeline-content {
  max-height: calc(100vh - 400px);
  overflow-y: auto;
}

.timeline {
  padding-left: 10px;
}

.timeline-step {
  background: white;
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.timeline-step h5 {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.timeline-step p {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
}

.timeline-step .el-tag {
  margin-top: 4px;
}

/* 响应式设计 */
@media (max-width: 1400px) {
  .timeline-panel {
    width: 400px;
  }
}

@media (max-width: 1200px) {
  .content-wrapper {
    flex-direction: column;
  }
  
  .timeline-panel {
    width: 100%;
    max-height: 500px;
  }
}
</style>
