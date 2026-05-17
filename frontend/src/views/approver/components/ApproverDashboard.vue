<template>
  <div class="dashboard-page">
    <!-- Hero区域 -->
    <el-card class="hero-card" shadow="never">
      <div class="hero-content">
        <div class="hero-copy">
          <div class="title-badge">APPROVER WORKBENCH</div>
          <h1>审批人员工作台</h1>
          <p>
            专注飞行计划审核与风险研判，确保每次飞行任务安全合规、高效审批。
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" class="btn-view-pending" @click="$emit('view-pending')">
              <el-icon class="btn-icon"><document-checked /></el-icon>
              查看待审批计划
            </el-button>
            <el-button size="large" class="btn-view-history" @click="$emit('view-history')">
              <el-icon class="btn-icon"><tickets /></el-icon>
              查看审批记录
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
                <div class="header-icon pending-icon">
                  <el-icon><document-checked /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">PENDING APPROVAL</span>
                  <h3>待审批计划</h3>
                </div>
              </div>
              <el-button type="primary" link @click="$emit('view-pending')">
                查看全部
                <el-icon><arrow-right /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="pendingPlans" stripe class="modern-table">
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
            <el-table-column label="风险等级" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="row.riskTag" effect="dark" round>
                  {{ row.riskLevel }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="$emit('review', row)">
                  审核
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="pendingPlans.length === 0" description="暂无待审批计划" :image-size="80" />
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card class="panel-card panel-card-full" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon process-icon">
                  <el-icon><trend-charts /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">AUDIT PROCESS</span>
                  <h3>审批流程</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="process-list">
            <div class="process-item" v-for="(step, index) in processSteps" :key="index">
              <div class="process-step" :style="{ background: getStepGradient(index) }">
                {{ String(index + 1).padStart(2, '0') }}
              </div>
              <div class="process-content">
                <strong>{{ step.title }}</strong>
                <p>{{ step.desc }}</p>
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
  DocumentChecked, TrendCharts, ArrowRight, Tickets, 
  Operation, Location, User, Clock, Warning, CircleCheck 
} from '@element-plus/icons-vue'

const props = defineProps({
  stats: {
    type: Array,
    default: () => []
  },
  pendingPlans: {
    type: Array,
    default: () => []
  },
  processSteps: {
    type: Array,
    default: () => [
      {
        title: '接收飞行计划',
        desc: '接收操作人员提交的飞行计划，进入待审批列表'
      },
      {
        title: '查看计划详情',
        desc: '核对无人机、驾驶员、空域与时间信息'
      },
      {
        title: '风险研判',
        desc: '结合风险研判结果，填写审批意见'
      },
      {
        title: '审批决策',
        desc: '审批结果同步给操作人员，并记录审批日志'
      }
    ]
  }
})

const emit = defineEmits(['view-pending', 'view-history', 'review'])

const heroCards = computed(() => {
  const defaultCards = [
    {
      title: '待审批计划',
      value: '0',
      desc: '等待当前账号处理',
      icon: Clock,
      gradient: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)'
    },
    {
      title: '今日已处理',
      value: '0',
      desc: '通过、驳回或退回补充',
      icon: CircleCheck,
      gradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)'
    },
    {
      title: '风险预警',
      value: '0',
      desc: '高风险待审批计划',
      icon: Warning,
      gradient: 'linear-gradient(135deg, #ef4444 0%, #dc2626 100%)'
    },
    {
      title: '时效预警',
      value: '0',
      desc: '超时或即将超时计划',
      icon: TrendCharts,
      gradient: 'linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%)'
    }
  ]
  return props.stats.length > 0 ? props.stats : defaultCards
})

const getStepGradient = (index) => {
  const gradients = [
    'linear-gradient(135deg, #3b82f6 0%, #2563eb 100%)',
    'linear-gradient(135deg, #10b981 0%, #059669 100%)',
    'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)',
    'linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%)'
  ]
  return gradients[index % gradients.length]
}
</script>

<style scoped>
/* 所有通用样式已移至 dashboard-components.css */
/* 此文件仅保留页面特定的样式 */


</style>
