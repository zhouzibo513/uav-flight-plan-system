<template>
  <div class="my-plans-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的飞行计划</span>
        </div>
      </template>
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

defineEmits(['view', 'withdraw', 'page-change'])
</script>

<style scoped>
.my-plans-page {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  font-weight: 700;
}

.table-pagination {
  margin-top: 18px;
  justify-content: flex-end;
}
</style>
