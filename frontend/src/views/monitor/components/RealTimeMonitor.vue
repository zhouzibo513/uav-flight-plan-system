<template>
  <div class="real-time-monitor">
    <!-- 顶部控制栏 -->
    <div class="monitor-toolbar">
      <div class="toolbar-left">
        <el-radio-group v-model="viewMode" size="default" @change="onViewModeChange">
          <el-radio-button label="map">地图模式</el-radio-button>
          <el-radio-button label="list">列表模式</el-radio-button>
        </el-radio-group>
        <el-select
          v-model="selectedUav"
          placeholder="选择监控无人机"
          clearable
          style="width: 260px; margin-left: 16px"
          @change="focusOnDroneByCode"
        >
          <el-option
            v-for="d in realTimeData"
            :key="d.planId"
            :label="`${d.uavCode || 'UAV-' + d.planId} - planId:${d.planId}`"
            :value="d.uavCode || 'UAV-' + d.planId"
          />
        </el-select>
      </div>
      <div class="toolbar-right">
        <el-tag v-if="sseConnected" type="success" effect="dark" size="small">SSE 已连接</el-tag>
        <el-tag v-else type="danger" effect="dark" size="small">SSE 断开</el-tag>
        <span style="margin-left: 8px; color: #909399; font-size: 12px">
          {{ realTimeData.length }} 架飞行中 | 轨迹点 {{ totalPoints }} 个
        </span>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="monitor-content">
      <!-- 地图模式 -->
      <div v-show="viewMode === 'map'" class="map-container" ref="mapContainerRef">
        <div ref="mapRef" class="map-wrapper" id="monitor-map"></div>
      </div>

      <!-- 列表模式 -->
      <div v-show="viewMode === 'list'" class="list-container">
        <el-table
          :data="realTimeData"
          stripe
          height="calc(100vh - 200px)"
          highlight-current-row
          @current-change="handleTableRowSelect"
        >
          <el-table-column prop="planId" label="计划ID" width="80" />
          <el-table-column prop="uavCode" label="无人机编号" width="130" />
          <el-table-column label="经度" width="120">
            <template #default="{ row }">{{ row.longitude }}</template>
          </el-table-column>
          <el-table-column label="纬度" width="120">
            <template #default="{ row }">{{ row.latitude }}</template>
          </el-table-column>
          <el-table-column prop="height" label="高度(m)" width="90" />
          <el-table-column prop="speed" label="速度(m/s)" width="90" />
          <el-table-column label="电量" width="100">
            <template #default="{ row }">
              <el-progress :percentage="row.battery" :stroke-width="6" :show-text="false" :color="getBatteryColor(row.battery)" />
              <span style="font-size: 12px; margin-left: 6px">{{ row.battery }}%</span>
            </template>
          </el-table-column>
          <el-table-column label="遥测状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getTelemetryTagType(row.telemetryStatus)" size="small" effect="light">
                {{ getTelemetryStatusText(row.telemetryStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="focusOnDrone(row)">定位</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 右侧信息面板 -->
      <div class="info-panel">
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header"><span>飞行统计</span></div>
          </template>
          <div class="stat-grid">
            <div class="stat-item">
              <span class="stat-label">在线无人机</span>
              <span class="stat-number">{{ realTimeData.length }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">总轨迹点</span>
              <span class="stat-number">{{ totalPoints }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">平均高度</span>
              <span class="stat-number">{{ avgHeight }}m</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">低电量</span>
              <span class="stat-number" style="color: #ef4444">{{ lowBatteryCount }}</span>
            </div>
          </div>
        </el-card>

        <el-card class="info-card drone-list" shadow="never">
          <template #header>
            <div class="card-header"><span>无人机状态</span></div>
          </template>
          <div class="drone-status-list">
            <div
              v-for="d in realTimeData"
              :key="d.planId"
              class="drone-status-item"
              :class="{ active: focusedPlanId === d.planId }"
              @click="focusOnDrone(d)"
            >
              <div class="drone-header">
                <span class="drone-code">{{ d.uavCode || 'UAV-' + d.planId }}</span>
                <el-tag :type="getTelemetryTagType(d.telemetryStatus)" size="small" effect="light">
                  {{ getTelemetryStatusText(d.telemetryStatus) }}
                </el-tag>
              </div>
              <div class="drone-info">
                <span>电:{{ d.battery }}%</span>
                <span>高:{{ d.height ? Math.round(d.height) : '-' }}m</span>
                <span>速:{{ d.speed }}m/s</span>
              </div>
              <el-progress :percentage="d.battery" :stroke-width="4" :show-text="false" :color="getBatteryColor(d.battery)" />
            </div>
            <el-empty v-if="realTimeData.length === 0" description="暂无飞行中的无人机" :image-size="60" />
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getAllRealtimeStatus, getTrajectory, getSseUrl } from '@/api/monitor'

// 修复 Leaflet 默认图标
delete L.Icon.Default.prototype._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
})

// 高德瓦片URL
const GAODE_TILE_URL = 'https://webrd01.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}'

const viewMode = ref('map')
const selectedUav = ref(null)
const realTimeData = ref([])
const focusedPlanId = ref(null)
const sseConnected = ref(false)
const trajectoryPolylines = {}

let map = null
let sseSource = null
let refreshTimer = null
let resizeObserver = null
const mapRef = ref(null)
const mapContainerRef = ref(null)
const markers = {}

// 计算属性
const totalPoints = computed(() => realTimeData.value.reduce((sum, d) => sum + (d.trajectoryPointCount || 0), 0))
const avgHeight = computed(() => {
  if (realTimeData.value.length === 0) return 0
  return Math.round(realTimeData.value.reduce((s, d) => s + (d.height || 0), 0) / realTimeData.value.length)
})
const lowBatteryCount = computed(() => realTimeData.value.filter(d => d.battery <= 20).length)

// 遥测状态映射（与后端 TelemetryStatus 对应：0=正常 1=低电量 2=信号弱 3=超区域 4=故障）
const getTelemetryTagType = (s) => {
  if (s === 0 || s === null || s === undefined) return 'success'
  if (s === 1) return 'warning'
  return 'danger'
}
const getTelemetryStatusText = (s) => {
  if (s === 0 || s === null || s === undefined) return '正常'
  if (s === 1) return '低电量'
  if (s === 2) return '信号弱'
  if (s === 3) return '超区域'
  if (s === 4) return '故障'
  return '未知'
}

const getBatteryColor = (b) => {
  if (b >= 60) return '#10b981'
  if (b >= 30) return '#f59e0b'
  return '#ef4444'
}

const getMarkerColor = (s) => {
  if (s === 0 || s === null || s === undefined) return '#10b981'
  if (s === 1) return '#f59e0b'
  return '#ef4444'
}

const createCustomIcon = (color) => {
  return L.divIcon({
    html: `<div style="background:${color};width:28px;height:28px;border-radius:50%;display:flex;align-items:center;justify-content:center;border:2px solid white;box-shadow:0 2px 6px rgba(0,0,0,0.3);font-size:12px;color:white;">✈</div>`,
    iconSize: [28, 28],
    iconAnchor: [14, 14],
    popupAnchor: [0, -14]
  })
}

// 初始化高德地图
const initMap = () => {
  if (map) return
  const container = document.getElementById('monitor-map')
  if (!container) return

  map = L.map('monitor-map').setView([32.060255, 118.796877], 13)

  L.tileLayer(GAODE_TILE_URL, {
    attribution: '&copy; 高德地图',
    maxZoom: 18,
    minZoom: 3
  }).addTo(map)

  L.control.scale({ metric: true, imperial: false }).addTo(map)

  // 延迟 invalidateSize 确保容器有最终尺寸
  setTimeout(() => { if (map) map.invalidateSize() }, 100)
  setTimeout(() => { if (map) map.invalidateSize() }, 500)
  setTimeout(() => { if (map) map.invalidateSize() }, 1500)

  // ResizeObserver 监听容器变化
  if (resizeObserver) resizeObserver.disconnect()
  resizeObserver = new ResizeObserver(() => {
    if (map) map.invalidateSize()
  })
  resizeObserver.observe(container)
}

// 在地图可见时需要 invalidateSize
const onViewModeChange = (mode) => {
  if (mode === 'map') {
    nextTick(() => {
      if (map) {
        setTimeout(() => map.invalidateSize(), 100)
      } else {
        initMap()
      }
    })
  }
}

// 暴露 refreshMapView 供父组件调用
const refreshMapView = () => {
  nextTick(() => {
    if (map) {
      setTimeout(() => map.invalidateSize(), 100)
    }
  })
}

defineExpose({ refreshMapView, onViewModeChange })

// 更新地图标记和轨迹
const updateMapDisplay = () => {
  if (!map || viewMode.value !== 'map') return

  // 清除旧标记
  Object.values(markers).forEach(m => map.removeLayer(m))
  Object.keys(markers).forEach(k => delete markers[k])

  realTimeData.value.forEach(d => {
    const lat = d.latitude != null ? Number(d.latitude) : null
    const lng = d.longitude != null ? Number(d.longitude) : null
    if (lat == null || lng == null) return

    const color = getMarkerColor(d.telemetryStatus)
    const icon = createCustomIcon(color)

    const popupHtml = `
      <div style="min-width:160px">
        <strong>${d.uavCode || 'UAV-' + d.planId}</strong><br/>
        经度: ${Number(lng).toFixed(6)}<br/>
        纬度: ${Number(lat).toFixed(6)}<br/>
        高度: ${d.height ? Math.round(d.height) : '-'}m<br/>
        速度: ${d.speed}m/s<br/>
        电量: ${d.battery}%<br/>
        状态: ${getTelemetryStatusText(d.telemetryStatus)}
      </div>`

    const marker = L.marker([lat, lng], { icon })
      .bindPopup(popupHtml)
      .addTo(map)

    markers[d.planId] = marker

    // 加载该无人机的轨迹线
    if (!trajectoryPolylines[d.planId]) {
      loadTrajectoryLine(d.planId)
    }
  })

  // 自动聚焦
  if (focusedPlanId.value && markers[focusedPlanId.value]) {
    const d = realTimeData.value.find(x => x.planId === focusedPlanId.value)
    if (d && d.latitude != null && d.longitude != null) {
      map.setView([Number(d.latitude), Number(d.longitude)], map.getZoom())
      markers[focusedPlanId.value].openPopup()
    }
  }
}

// 加载轨迹线
const loadTrajectoryLine = async (planId) => {
  try {
    const points = await getTrajectory(planId)
    if (!points || points.length < 2) return

    const latlngs = points.map(p => [Number(p.latitude), Number(p.longitude)])
    const polyline = L.polyline(latlngs, {
      color: '#3b82f6',
      weight: 2,
      opacity: 0.6,
      dashArray: '5, 8'
    })

    if (map) {
      polyline.addTo(map)
      trajectoryPolylines[planId] = polyline
    }
  } catch (e) {
    // 静默处理
  }
}

// 清除所有轨迹线
const clearTrajectoryLines = () => {
  Object.values(trajectoryPolylines).forEach(l => {
    if (map) map.removeLayer(l)
  })
  Object.keys(trajectoryPolylines).forEach(k => delete trajectoryPolylines[k])
}

// 获取实时数据
const fetchRealtimeData = async () => {
  try {
    const data = await getAllRealtimeStatus()
    if (data && Array.isArray(data)) {
      // 归一化：有些字段名可能不同
      realTimeData.value = data.map(d => ({
        planId: d.planId,
        uavCode: d.uavCode,
        longitude: d.longitude,
        latitude: d.latitude,
        height: d.height,
        speed: d.speed,
        heading: d.heading,
        battery: d.battery,
        signalStrength: d.signalStrength,
        telemetryStatus: d.telemetryStatus,
        trajectoryPointCount: d.trajectoryPointCount || 0,
        running: d.running
      }))
      updateMapDisplay()
    }
  } catch (e) {
    console.error('获取实时数据失败:', e)
  }
}

// SSE 连接
const connectSSE = () => {
  if (sseSource) {
    sseSource.close()
  }

  const url = getSseUrl()
  sseSource = new EventSource(url)

  sseSource.addEventListener('connected', () => {
    sseConnected.value = true
  })

  sseSource.addEventListener('telemetry', (event) => {
    try {
      const data = JSON.parse(event.data)
      if (data && Array.isArray(data)) {
        // SSE 推送的是完整列表，替换而非增量
        realTimeData.value = data.map(d => ({
          planId: d.planId,
          uavCode: d.uavCode,
          longitude: d.longitude,
          latitude: d.latitude,
          height: d.height,
          speed: d.speed,
          heading: d.heading,
          battery: d.battery,
          signalStrength: d.signalStrength,
          telemetryStatus: d.telemetryStatus,
          trajectoryPointCount: d.trajectoryPointCount || 0,
          running: d.running
        }))
        updateMapDisplay()
      }
    } catch (e) {
      // ignore parse errors
    }
  })

  sseSource.onerror = () => {
    sseConnected.value = false
    sseSource.close()
    // 5秒后重连
    setTimeout(connectSSE, 5000)
  }

  sseSource.onopen = () => {
    sseConnected.value = true
  }
}

// 聚焦无人机
const focusOnDrone = (d) => {
  focusedPlanId.value = d.planId
  if (viewMode.value !== 'map') {
    viewMode.value = 'map'
    nextTick(() => {
      initMap()
      setTimeout(() => {
        updateMapDisplay()
        if (map) map.invalidateSize()
      }, 200)
    })
  } else {
    if (d.latitude != null && d.longitude != null) {
      map.setView([Number(d.latitude), Number(d.longitude)], 14)
      if (markers[d.planId]) markers[d.planId].openPopup()
    }
  }
}

const focusOnDroneByCode = (code) => {
  const d = realTimeData.value.find(x => (x.uavCode || 'UAV-' + x.planId) === code)
  if (d) focusOnDrone(d)
}

const handleTableRowSelect = (row) => {
  if (row) focusOnDrone(row)
}

// 刷新地图
const refreshMapViewPublic = () => {
  if (map) {
    setTimeout(() => map.invalidateSize(), 100)
  }
}

// 生命周期
onMounted(async () => {
  await nextTick()
  initMap()
  await fetchRealtimeData()
  connectSSE()

  // 5秒轮询作为 SSE 的 fallback
  refreshTimer = setInterval(() => {
    if (!sseConnected.value) {
      fetchRealtimeData()
    }
  }, 5000)
})

onUnmounted(() => {
  if (sseSource) sseSource.close()
  if (refreshTimer) clearInterval(refreshTimer)
  if (resizeObserver) resizeObserver.disconnect()
  clearTrajectoryLines()
  Object.values(markers).forEach(m => { if (map) map.removeLayer(m) })
  if (map) {
    map.remove()
    map = null
  }
})
</script>

<style scoped>
.real-time-monitor {
  padding: 0;
}

.monitor-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.toolbar-left, .toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.monitor-content {
  display: flex;
  gap: 16px;
}

.map-container, .list-container {
  flex: 1;
  min-width: 0;
}

.map-container {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}

.map-wrapper {
  width: 100%;
  height: calc(100vh - 200px);
  min-height: 400px !important;
}

.map-wrapper :deep(.leaflet-container) {
  width: 100%;
  height: 100%;
  min-height: 400px !important;
}

.info-panel {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-card {
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.info-card :deep(.el-card__header) {
  padding: 10px 14px;
  border-bottom: 1px solid #e2e8f0;
}

.info-card :deep(.el-card__body) {
  padding: 12px;
}

.card-header {
  font-weight: 700;
  color: #1e293b;
}

.stat-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.stat-item {
  text-align: center;
  padding: 10px 4px;
  background: #f8fafc;
  border-radius: 8px;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 4px;
}

.stat-number {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
}

.drone-status-list {
  max-height: 320px;
  overflow-y: auto;
}

.drone-status-item {
  padding: 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 4px;
}

.drone-status-item:hover {
  background: #f1f5f9;
}

.drone-status-item.active {
  background: #eff6ff;
  border: 1px solid #3b82f6;
}

.drone-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.drone-code {
  font-weight: 600;
  font-size: 13px;
  color: #1e293b;
}

.drone-info {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #64748b;
  margin-bottom: 6px;
}
</style>
