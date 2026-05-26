<template>
  <div class="sim-test">
    <h2>无人机模拟飞行 — 联调测试页</h2>
    <p class="hint">无需登录。先确保后端 8080 已启动，并执行 simulation_test_seed.sql。</p>

    <el-card class="block">
      <template #header>1. 计划</template>
      <el-button type="primary" :loading="loading.create" @click="handleCreatePlan">
        创建测试计划（已通过）
      </el-button>
      <span v-if="planId" class="plan-id">当前 planId: <strong>{{ planId }}</strong></span>
      <el-input v-else v-model="manualPlanId" placeholder="或手动输入已有 planId" style="width: 200px; margin-left: 12px" />
    </el-card>

    <el-card class="block">
      <template #header>2. 操作员 — 开始 / 停止飞行</template>
      <el-button type="success" :disabled="!effectivePlanId" :loading="loading.start" @click="handleStart">
        开始模拟飞行
      </el-button>
      <el-button type="danger" :disabled="!effectivePlanId" :loading="loading.stop" @click="handleStop">
        停止模拟飞行
      </el-button>
    </el-card>

    <el-card class="block">
      <template #header>3. 监控人员 — 查看实时与轨迹</template>
      <el-button :disabled="!effectivePlanId" :loading="loading.status" @click="fetchStatus">刷新实时状态</el-button>
      <el-button :disabled="!effectivePlanId" :loading="loading.traj" @click="fetchTrajectory">刷新轨迹</el-button>
      <el-switch v-model="autoPoll" active-text="自动轮询(2s)" style="margin-left: 16px" />
    </el-card>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>实时状态</template>
          <pre v-if="statusJson" class="json">{{ statusJson }}</pre>
          <el-empty v-else description="点击刷新或开启轮询" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>轨迹点 ({{ trajectory.length }})</template>
          <el-table :data="trajectory.slice(-20)" size="small" max-height="320">
            <el-table-column prop="receiveTime" label="时间" width="160" />
            <el-table-column prop="longitude" label="经度" width="100" />
            <el-table-column prop="latitude" label="纬度" width="100" />
            <el-table-column prop="battery" label="电量" width="60" />
            <el-table-column prop="speed" label="速度" width="70" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onUnmounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  createTestPlan,
  startSimulation,
  stopSimulation,
  getStatus,
  getTrajectory,
} from '@/api/simulation'

const planId = ref(null)
const manualPlanId = ref('')
const autoPoll = ref(false)
const statusJson = ref('')
const trajectory = ref([])
const loading = ref({ create: false, start: false, stop: false, status: false, traj: false })

const effectivePlanId = computed(() => planId.value || (manualPlanId.value ? Number(manualPlanId.value) : null))

let pollTimer = null

async function handleCreatePlan() {
  loading.value.create = true
  try {
    const res = await createTestPlan({ planName: '联调测试计划-' + Date.now() })
    planId.value = res.data
    ElMessage.success('已创建计划 id=' + res.data)
  } finally {
    loading.value.create = false
  }
}

async function handleStart() {
  loading.value.start = true
  try {
    await startSimulation(effectivePlanId.value)
    ElMessage.success('模拟飞行已启动')
    autoPoll.value = true
    await fetchStatus()
  } finally {
    loading.value.start = false
  }
}

async function handleStop() {
  loading.value.stop = true
  try {
    await stopSimulation(effectivePlanId.value)
    ElMessage.success('模拟飞行已停止')
    autoPoll.value = false
    await fetchStatus()
    await fetchTrajectory()
  } finally {
    loading.value.stop = false
  }
}

async function fetchStatus() {
  if (!effectivePlanId.value) return
  loading.value.status = true
  try {
    const res = await getStatus(effectivePlanId.value)
    statusJson.value = JSON.stringify(res.data, null, 2)
  } finally {
    loading.value.status = false
  }
}

async function fetchTrajectory() {
  if (!effectivePlanId.value) return
  loading.value.traj = true
  try {
    const res = await getTrajectory(effectivePlanId.value)
    trajectory.value = res.data || []
  } finally {
    loading.value.traj = false
  }
}

watch(autoPoll, (on) => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
  if (on && effectivePlanId.value) {
    pollTimer = setInterval(() => {
      fetchStatus()
      fetchTrajectory()
    }, 2000)
  }
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.sim-test {
  max-width: 1100px;
  margin: 24px auto;
  padding: 0 16px;
}
.hint {
  color: #666;
  font-size: 14px;
}
.block {
  margin-bottom: 16px;
}
.plan-id {
  margin-left: 16px;
}
.json {
  font-size: 12px;
  max-height: 360px;
  overflow: auto;
  background: #f5f5f5;
  padding: 12px;
  border-radius: 4px;
}
</style>
