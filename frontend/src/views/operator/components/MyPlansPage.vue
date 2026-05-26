<template>
  <div class="my-plans-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的飞行计划</span>
        </div>
      </template>
      <el-form class="query-form" :inline="true" :model="queryForm" @submit.prevent>
        <el-form-item label="计划编号">
          <el-input v-model="queryForm.planNo" placeholder="请输入计划编号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="计划名称">
          <el-input v-model="queryForm.planName" placeholder="请输入计划名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="无人机ID">
          <el-input v-model="queryForm.uavId" placeholder="请输入无人机ID" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="待审批" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已驳回" :value="3" />
            <el-option label="退回补充" :value="4" />
            <el-option label="同步" :value="5" />
            <el-option label="监控中" :value="6" />
            <el-option label="完成" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="$emit('search')">查找</el-button>
          <el-button @click="$emit('reset')">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="plans" stripe style="width: 100%">
        <el-table-column prop="code" label="计划编号" width="180" />
        <el-table-column prop="name" label="计划名称" />
        <el-table-column prop="type" label="任务类型" width="120" />
        <el-table-column prop="area" label="飞行区域" />
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="审批状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.tag">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$emit('view', row)">查看</el-button>
            <el-button v-if="row.statusCode === 1 || row.status === '待审批'" type="danger" link @click="$emit('withdraw', row)">撤回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-if="total > pageSize"
        class="table-pagination"
        background
        layout="prev, pager, next"
        :current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        @current-change="$emit('page-change', $event)"
      />
    </el-card>
  </div>
</template>

<script setup>
defineProps({
  queryForm: {
    type: Object,
    default: () => ({
      planNo: '',
      planName: '',
      uavId: '',
      status: ''
    })
  },
  plans: {
    type: Array,
    default: () => []
  },
  total: {
    type: Number,
    default: 0
  },
  pageNum: {
    type: Number,
    default: 1
  },
  pageSize: {
    type: Number,
    default: 10
  }
})

defineEmits(['view', 'withdraw', 'search', 'reset', 'page-change'])
</script>

<style scoped>
.my-plans-page {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  font-weight: 700;
}

.query-form {
  margin-bottom: 16px;
  padding: 12px 16px 0;
  border-radius: 10px;
  background: #f8fafc;
}

.table-pagination {
  margin-top: 18px;
  justify-content: flex-end;
}
</style>
