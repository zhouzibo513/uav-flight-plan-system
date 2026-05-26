<template>
  <div class="monitor-history">
    <!-- 飞行记录表格 -->
    <el-card class="history-list-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>已完成飞行记录</span>
          <el-button type="primary" size="small" @click="fetchCompletedPlans" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table :data="completedPlans" stripe v-loading="loading" class="history-table">
        <el-table-column prop="planId" label="计划ID" width="80" />
        <el-table-column prop="planNo" label="计划编号" width="150" />
        <el-table-column prop="planName" label="任务名称" min-width="160" />
        <el-table-column prop="uavCode" label="无人机编号" width="120" />
        <el-table-column prop="taskTypeName" label="任务类型" width="90" />
        <el-table-column prop="flightHeight" label="飞行高度(m)" width="110" />
        <el-table-column prop="updateTime" label="完成时间" width="170" />
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openPlayback(row)">
              <el-icon><VideoPlay /></el-icon>
              轨迹回放
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && completedPlans.length === 0" description="暂无已完成的飞行记录" />
    </el-card>

    <!-- 轨迹回放弹窗 -->
    <el-dialog
      v-model="playbackVisible"
      title="飞行轨迹回放"
      width="960px"
      :close-on-click-modal="false"
      destroy-on-close
      @opened="initPlaybackMap"
      @closed="cleanupPlaybackMap"
      class="playback-dialog"
    >
      <div class="playback-container">
        <div class="playback-map" ref="playbackMapRef" id="playback-map"></div>
        <div class="playback-controls">
          <div class="task-info">
            <div class="info-item">
              <span class="label">计划编号：</span>
              <span class="value">{{ currentTask?.planNo }}</span>
            </div>
            <div class="info-item">
              <span class="label">任务名称：</span>
              <span class="value">{{ currentTask?.planName }}</span>
            </div>
            <div class="info-item">
              <span class="label">轨迹点数：</span>
              <span class="value">{{ trajectoryData.length }}</span>
            </div>
          </div>
          <div class="playback-slider">
            <el-slider
              v-model="playbackIndex"
              :min="0"
              :max="trajectoryData.length - 1"
              :disabled="trajectoryData.length === 0"
              :format-tooltip="(val) => `点 ${val + 1}/${trajectoryData.length}`"
              @change="seekPlayback"
            />
            <div class="time-display" v-if="currentPoint">
              高度: {{ currentPoint.height }}m | 速度: {{ currentPoint.speed }}m/s | 电量: {{ currentPoint.battery }}%
            </div>
          </div>
          <div class="playback-buttons">
            <el-button-group>
              <el-button @click="stepBackward" :disabled="playbackIndex <= 0">
                <el-icon><DArrowLeft /></el-icon>
              </el-button>
              <el-button :type="isPlaying ? 'primary' : 'default'" @click="togglePlayback" :disabled="trajectoryData.length === 0">
                <el-icon><component :is="isPlaying ? 'VideoPause' : 'VideoPlay'" /></el-icon>
                {{ isPlaying ? '暂停' : '播放' }}
              </el-button>
              <el-button @click="stepForward" :disabled="playbackIndex >= trajectoryData.length - 1">
                <el-icon><DArrowRight /></el-icon>
              </el-button>
              <el-button @click="cycleSpeed">
                {{ speed }}x
              </el-button>
            </el-button-group>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, VideoPlay, VideoPause, DArrowLeft, DArrowRight } from '@element-plus/icons-vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getCompletedPlans, getTrajectory } from '@/api/monitor'

// 修复 Leaflet 默认图标
delete L.Icon.Default.prototype._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
})

const GAODE_TILE_URL = 'https://webrd01.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}'

const loading = ref(false)
const completedPlans = ref([])

// 回放相关
const playbackVisible = ref(false)
const currentTask = ref(null)
const trajectoryData = ref([])
const playbackIndex = ref(0)
const isPlaying = ref(false)
const speed = ref(1)

let playbackMap = null
let playbackTimer = null
let greyPolyline = null
let activePolyline = null
let droneMarker = null
const playbackMapRef = ref(null)

const currentPoint = computed(() => {
  if (trajectoryData.value.length === 0) return null
  return trajectoryData.value[playbackIndex.value] || null
})

// 获取已完成计划
const fetchCompletedPlans = async () => {
  loading.value = true
  try {
    const data = await getCompletedPlans()
    completedPlans.value = data || []
  } catch (e) {
    console.error('获取已完成计划失败:', e)
    ElMessage.error('获取飞行记录失败')
  } finally {
    loading.value = false
  }
}

// 打开回放弹窗：先加载轨迹，再打开弹窗（避免弹窗打开时数据为空）
const openPlayback = async (plan) => {
  currentTask.value = plan
  playbackIndex.value = 0
  isPlaying.value = false
  trajectoryData.value = []

  // 先加载轨迹数据
  try {
    const points = await getTrajectory(plan.planId)
    trajectoryData.value = points || []
  } catch (e) {
    console.error('获取轨迹失败:', e)
    ElMessage.error('获取轨迹数据失败')
    return
  }

  if (trajectoryData.value.length === 0) {
    ElMessage.warning('该计划没有轨迹数据')
    return
  }

  // 数据就绪后再打开弹窗
  playbackVisible.value = true
}

// 关闭弹窗时清理地图实例
const cleanupPlaybackMap = () => {
  if (playbackTimer) clearInterval(playbackTimer)
  isPlaying.value = false
  if (playbackMap) {
    playbackMap.remove()
    playbackMap = null
  }
  greyPolyline = null
  activePolyline = null
  droneMarker = null
}

// 初始化回放地图（弹窗 @opened 时调用，此时 trajectoryData 已有数据）
const initPlaybackMap = async () => {
  await nextTick()

  const container = document.getElementById('playback-map')
  if (!container) return

  // 销毁旧地图
  if (playbackMap) {
    playbackMap.remove()
    playbackMap = null
  }
  greyPolyline = null
  activePolyline = null
  droneMarker = null

  playbackMap = L.map('playback-map').setView([32.060255, 118.796877], 13)

  L.tileLayer(GAODE_TILE_URL, {
    attribution: '&copy; 高德地图',
    maxZoom: 18,
    minZoom: 3
  }).addTo(playbackMap)

  L.control.scale({ metric: true, imperial: false }).addTo(playbackMap)

  // 延迟确保容器尺寸正确
  setTimeout(() => { if (playbackMap) playbackMap.invalidateSize() }, 100)
  setTimeout(() => { if (playbackMap) playbackMap.invalidateSize() }, 500)

  // 绘制完整轨迹线（灰色背景）
  if (trajectoryData.value.length >= 2) {
    const allLatlngs = trajectoryData.value.map(p => [Number(p.latitude), Number(p.longitude)])

    greyPolyline = L.polyline(allLatlngs, {
      color: '#94a3b8',
      weight: 3,
      opacity: 0.6,
      dashArray: '5, 8'
    }).addTo(playbackMap)

    // 适配视野
    playbackMap.fitBounds(greyPolyline.getBounds(), { padding: [30, 30] })

    // 绘制已走过轨迹（初始无）及无人机标记
    playbackIndex.value = 0
    updatePlaybackMarker()
  }
}

// 更新回放标记
const updatePlaybackMarker = () => {
  if (!playbackMap || trajectoryData.value.length === 0) return

  const idx = playbackIndex.value
  const pt = trajectoryData.value[idx]
  if (!pt) return

  const latlng = [Number(pt.latitude), Number(pt.longitude)]

  // 更新已走过的轨迹（蓝色）
  if (activePolyline) playbackMap.removeLayer(activePolyline)
  const walked = trajectoryData.value.slice(0, idx + 1).map(p => [Number(p.latitude), Number(p.longitude)])
  activePolyline = L.polyline(walked, {
    color: '#3b82f6',
    weight: 4,
    opacity: 0.9
  }).addTo(playbackMap)

  // 更新无人机标记
  if (droneMarker) playbackMap.removeLayer(droneMarker)
  droneMarker = L.marker(latlng, {
    icon: L.divIcon({
      html: `<div style="background:#3b82f6;width:24px;height:24px;border-radius:50%;display:flex;align-items:center;justify-content:center;border:2px solid white;box-shadow:0 2px 6px rgba(0,0,0,0.3);font-size:10px;color:white;">✈</div>`,
      iconSize: [24, 24],
      iconAnchor: [12, 12]
    })
  }).addTo(playbackMap)
    .bindPopup(`
      点 ${idx + 1}/${trajectoryData.value.length}<br/>
      高度: ${pt.height}m<br/>
      速度: ${pt.speed}m/s<br/>
      电量: ${pt.battery}%
    `)

  // 平移地图跟随
  playbackMap.panTo(latlng, { animate: false })
}

// 播放控制
const togglePlayback = () => {
  if (trajectoryData.value.length === 0) return
  isPlaying.value = !isPlaying.value
  if (isPlaying.value) {
    playbackTimer = setInterval(() => {
      if (playbackIndex.value >= trajectoryData.value.length - 1) {
        isPlaying.value = false
        clearInterval(playbackTimer)
        return
      }
      playbackIndex.value++
      updatePlaybackMarker()
    }, 200 / speed.value)
  } else {
    if (playbackTimer) clearInterval(playbackTimer)
  }
}

const stepForward = () => {
  if (playbackIndex.value < trajectoryData.value.length - 1) {
    playbackIndex.value++
    updatePlaybackMarker()
  }
}

const stepBackward = () => {
  if (playbackIndex.value > 0) {
    playbackIndex.value--
    updatePlaybackMarker()
  }
}

const cycleSpeed = () => {
  const speeds = [1, 2, 4, 0.5]
  const idx = speeds.indexOf(speed.value)
  speed.value = speeds[(idx + 1) % speeds.length]
  if (isPlaying.value) {
    // 重启定时器以应用新速度
    if (playbackTimer) clearInterval(playbackTimer)
    playbackTimer = setInterval(() => {
      if (playbackIndex.value >= trajectoryData.value.length - 1) {
        isPlaying.value = false
        clearInterval(playbackTimer)
        return
      }
      playbackIndex.value++
      updatePlaybackMarker()
    }, 200 / speed.value)
  }
}

const seekPlayback = (val) => {
  playbackIndex.value = val
  updatePlaybackMarker()
}

onMounted(() => {
  fetchCompletedPlans()
})

onUnmounted(() => {
  if (playbackTimer) clearInterval(playbackTimer)
  if (playbackMap) {
    playbackMap.remove()
    playbackMap = null
  }
})
</script>

<style scoped>
.monitor-history {
  padding: 0;
}

.history-list-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 700;
  color: #1e293b;
}

.history-table :deep(.el-table__header th) {
  background: #f8fafc;
  color: #475569;
  font-weight: 600;
}

.history-table :deep(.el-table__row) {
  cursor: pointer;
}

.history-table :deep(.el-table__row:hover) {
  background: #f8fafc;
}

/* 回放弹窗 */
.playback-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.playback-map {
  width: 100%;
  height: 440px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}

.playback-map :deep(.leaflet-container) {
  width: 100%;
  height: 100%;
}

.playback-controls {
  padding: 16px 20px;
  background: #f8fafc;
  border-radius: 12px;
}

.task-info {
  display: flex;
  gap: 32px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e2e8f0;
  flex-wrap: wrap;
}

.info-item .label {
  color: #64748b;
  font-size: 13px;
}

.info-item .value {
  font-weight: 500;
  color: #1e293b;
}

.playback-slider {
  margin-bottom: 16px;
}

.time-display {
  text-align: center;
  font-size: 12px;
  color: #64748b;
  margin-top: 8px;
}

.playback-buttons {
  display: flex;
  justify-content: center;
}
</style>
