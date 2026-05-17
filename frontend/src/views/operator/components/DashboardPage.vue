<template>
  <div class="dashboard-page">
    <!-- Hero区域 -->
    <el-card class="hero-card" shadow="never">
      <div class="hero-content">
        <div class="hero-copy">
          <div class="title-badge">OPERATOR WORKBENCH</div>
          <h1>操作人员工作台</h1>
          <p>
            以个人中心同款视觉语言统一工作台风格，聚焦计划管理、空域校验、审批进度和无人机绑定状态。
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" class="btn-create-plan" @click="$emit('create-plan')">
              <el-icon class="btn-icon"><plus /></el-icon>
              新建飞行计划
            </el-button>
            <el-button size="large" class="btn-view-plans" @click="$emit('view-all')">
              <el-icon class="btn-icon"><document /></el-icon>
              查看我的计划
            </el-button>
          </div>
        </div>

        <div class="hero-metrics">
          <div class="hero-mini-card" v-for="(item, index) in heroCards" :key="item.title">
            <div class="mini-card-icon" :style="{ background: item.gradient }">
              <el-icon :size="24"><component :is="item.icon" /></el-icon>
            </div>
            <span class="mini-label">{{ item.title }}</span>
            <strong class="mini-value">{{ item.value }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 内容区域 -->
    <el-row :gutter="20" class="content-section">
      <el-col :xs="24" :lg="16">
        <el-card class="panel-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon data-icon">
                  <el-icon><document /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">RECENT PLANS</span>
                  <h3>最近提交计划</h3>
                </div>
              </div>
              <el-button type="primary" link @click="$emit('view-all')">
                查看全部
                <el-icon><arrow-right /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="recentPlans" stripe class="modern-table">
            <el-table-column prop="code" label="计划编号" width="150">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><tickets /></el-icon>
                  <span>{{ row.code }}</span>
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
            <el-table-column prop="area" label="飞行区域">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><location /></el-icon>
                  <span>{{ row.area }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="计划时间" width="160">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><clock /></el-icon>
                  <span>{{ row.time }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.tag" effect="dark" round>
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card class="panel-card panel-card-full" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon flow-icon">
                  <el-icon><trend-charts /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">PROCESS</span>
                  <h3>提交流程</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="process-list">
            <div class="process-item" v-for="(step, index) in processSteps" :key="index">
              <div class="process-step" :style="{ background: getStepGradient(index) }">
                {{ index + 1 }}
              </div>
              <div class="process-content">
                <strong>步骤 {{ index + 1 }}</strong>
                <p>{{ step }}</p>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { 
  Document, TrendCharts, Plus, ArrowRight, Tickets, 
  Operation, Location, Clock, CircleCheck, MapLocation 
} from '@element-plus/icons-vue'

defineProps({
  stats: {
    type: Array,
    default: () => []
  },
  recentPlans: {
    type: Array,
    default: () => []
  },
  processSteps: {
    type: Array,
    default: () => [
      '创建飞行计划草稿',
      '填写完整飞行信息（时间、空域、无人机）',
      '提交计划等待审批',
      '跟踪审批进度与结果'
    ]
  }
})

defineEmits(['view-all', 'create-plan'])

const heroCards = computed(() => [
  { 
    title: '累计计划', 
    value: '128', 
    desc: '当前账号下的飞行计划总数',
    icon: 'Document',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  { 
    title: '待审批', 
    value: '5', 
    desc: '等待审批人员审核的任务',
    icon: 'Clock',
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  { 
    title: '已通过', 
    value: '112', 
    desc: '已通过审批可执行的计划',
    icon: 'CircleCheck',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  { 
    title: '空域校验', 
    value: '156', 
    desc: '已完成空域校验的次数',
    icon: 'MapLocation',
    gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  }
])

const getStepGradient = (index) => {
  const gradients = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  ]
  return gradients[index % gradients.length]
}
</script>

<style scoped>
/* 所有通用样式已移至 dashboard-components.css */
/* 此文件仅保留页面特定的样式 */
</style>