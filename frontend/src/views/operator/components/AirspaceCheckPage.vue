<template>
  <div class="airspace-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>空域环境校验</span>
        </div>
      </template>
      <el-form :model="airspaceForm" label-width="120px">
        <el-form-item label="飞行区域">
          <el-input v-model="airspaceForm.area" placeholder="请输入飞行区域" />
        </el-form-item>
        <el-form-item label="飞行高度">
          <el-input-number v-model="airspaceForm.height" :min="0" :max="3000" style="width: 100%" />
          <span style="margin-left: 8px">米</span>
        </el-form-item>
        <el-form-item label="飞行时间">
          <el-date-picker v-model="airspaceForm.time" type="datetimerange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" style="width: 100%" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="$emit('check')">开始校验</el-button>
        </el-form-item>
      </el-form>

      <el-alert v-if="airspaceResult" :title="airspaceResult.title" :type="airspaceResult.type" :closable="false" show-icon style="margin-top: 20px">
        {{ airspaceResult.message }}
      </el-alert>
    </el-card>
  </div>
</template>

<script setup>
defineProps({
  airspaceForm: {
    type: Object,
    default: () => ({})
  },
  airspaceResult: {
    type: Object,
    default: null
  }
})

defineEmits(['check'])
</script>

<style scoped>
.airspace-page {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  font-weight: 700;
}
</style>
