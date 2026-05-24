<template>
  <div class="drafts-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>计划草稿箱</span>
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
        <!-- 状态搜索已移除（草稿不展示状态筛选） -->
        <el-form-item>
          <el-button type="primary" @click="$emit('search')">查找</el-button>
          <el-button @click="$emit('reset')">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="drafts" stripe style="width: 100%">
        <el-table-column prop="code" label="计划编号" width="180" />
        <el-table-column prop="name" label="草稿名称" />
        <el-table-column prop="type" label="任务类型" width="120" />
        <el-table-column prop="area" label="飞行区域" />
        <el-table-column prop="updateTime" label="最近保存时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$emit('edit', row)">继续编辑</el-button>
            <el-button type="danger" link @click="$emit('delete', row)">删除</el-button>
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
      uavId: ''
    })
  },
  drafts: {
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

defineEmits(['edit', 'delete', 'page-change', 'search', 'reset'])
</script>

<style scoped>
.drafts-page {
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
