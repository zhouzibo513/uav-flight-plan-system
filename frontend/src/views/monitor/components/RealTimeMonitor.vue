<template>
  <div class="real-time-monitor">
    <!-- 顶部控制栏 -->
    <div class="monitor-toolbar">
      <div class="toolbar-left">
        <el-radio-group v-model="viewMode" size="default">
          <el-radio-button label="map">地图模式</el-radio-button>
          <el-radio-button label="list">列表模式</el-radio-button>
        </el-radio-group>
        <el-select 
          v-model="localSelectedTaskId" 
          placeholder="选择监控任务" 
          clearable 
          style="width: 260px; margin-left: 16px"
          popper-class="monitor-task-select"
        >
          <el-option
            v-for="task in activeTaskList"
            :key="task.planId"
            :label="`${task.planNo} - ${task.planName}`"
            :value="task.planId"
          />
        </el-select>
      </div>
      <div class="toolbar-right">
        <el-button-group>
          <el-button :type="isAutoRefresh ? 'primary' : 'default'" @click="toggleAutoRefresh">
            <el-icon><Refresh /></el-icon>
            {{ isAutoRefresh ? '自动刷新中' : '手动刷新' }}
          </el-button>
          <el-button @click="exportData">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
          <el-button @click="toggleFullscreen">
            <el-icon><FullScreen /></el-icon>
            全屏
          </el-button>
        </el-button-group>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="monitor-content">
      <!-- 地图模式 -->
      <div v-if="viewMode === 'map'" class="map-container">
        <div ref="mapRef" class="map-wrapper" id="monitor-map"></div>
        
        <!-- 地图覆盖层 - 无人机详情面板 -->
        <div v-if="selectedDrone" class="drone-detail-panel">
          <div class="panel-header">
            <div class="drone-info">
              <el-icon><VideoCamera /></el-icon>
              <span>{{ selectedDrone.uavCode }}</span>
              <el-tag :type="getStatusType(selectedDrone.status)" size="small" effect="dark">
                {{ getStatusText(selectedDrone.status) }}
              </el-tag>
            </div>
            <el-button text @click="selectedDrone = null">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
          <div class="panel-body">
            <div class="info-row">
              <span class="label">计划编号</span>
              <span class="value">{{ selectedDrone.planNo }}</span>
            </div>
            <div class="info-row">
              <span class="label">当前位置</span>
              <span class="value">{{ selectedDrone.longitude }}, {{ selectedDrone.latitude }}</span>
            </div>
            <div class="info-row">
              <span class="label">高度</span>
              <span class="value">{{ selectedDrone.height }} m</span>
            </div>
            <div class="info-row">
              <span class="label">速度</span>
              <span class="value">{{ selectedDrone.speed }} m/s</span>
            </div>
            <div class="info-row">
              <span class="label">电量</span>
              <div class="battery-bar">
                <el-progress :percentage="selectedDrone.battery" :stroke-width="8" :color="getBatteryColor(selectedDrone.battery)" />
              </div>
            </div>
            <div class="info-row">
              <span class="label">信号强度</span>
              <span class="value">{{ selectedDrone.signalStrength }} dB</span>
            </div>
          </div>
        </div>
        
        <!-- 地图图例 -->
        <div class="map-legend">
          <div class="legend-title">图例</div>
          <div class="legend-item">
            <span class="legend-dot normal"></span>
            <span>正常</span>
          </div>
          <div class="legend-item">
            <span class="legend-dot warning"></span>
            <span>低电量</span>
          </div>
          <div class="legend-item">
            <span class="legend-dot danger"></span>
            <span>异常/告警</span>
          </div>
        </div>
      </div>

      <!-- 列表模式 -->
      <div v-else class="list-container">
        <el-table 
          :data="realTimeData" 
          stripe 
          class="monitor-table" 
          height="calc(100vh - 200px)"
          highlight-current-row
          @current-change="handleTableRowSelect"
        >
          <el-table-column prop="planNo" label="计划编号" width="150" />
          <el-table-column prop="planName" label="任务名称" min-width="160" />
          <el-table-column prop="uavCode" label="无人机编号" width="120" />
          <el-table-column prop="longitude" label="经度" width="130" />
          <el-table-column prop="latitude" label="纬度" width="130" />
          <el-table-column prop="height" label="高度(m)" width="90" />
          <el-table-column prop="speed" label="速度(m/s)" width="90" />
          <el-table-column prop="battery" label="电量" width="100">
            <template #default="{ row }">
              <el-progress :percentage="row.battery" :stroke-width="6" :show-text="false" :color="getBatteryColor(row.battery)" />
              <span style="font-size: 12px; margin-left: 8px">{{ row.battery }}%</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small" effect="light">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="focusOnDrone(row)">
                定位
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 右侧信息面板 -->
      <div class="info-panel">
        <!-- 飞行统计 -->
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>飞行统计</span>
            </div>
          </template>
          <div class="stat-grid">
            <div class="stat-item">
              <span class="stat-label">在线无人机</span>
              <span class="stat-number">{{ onlineCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">任务中</span>
              <span class="stat-number">{{ activeTaskList.length }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">今日告警</span>
              <span class="stat-number" style="color: #ef4444">{{ todayAlertCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">平均高度</span>
              <span class="stat-number">{{ avgHeight }}m</span>
            </div>
          </div>
        </el-card>

        <!-- 最新告警 -->
        <el-card class="info-card alert-list" shadow="never">
          <template #header>
            <div class="card-header">
              <span>实时告警</span>
              <el-tag v-if="realtimeAlerts.length > 0" type="danger" size="small">{{ realtimeAlerts.length }}条新告警</el-tag>
            </div>
          </template>
          <div v-for="alert in realtimeAlerts.slice(0, 5)" :key="alert.id" class="alert-item">
            <div class="alert-dot" :class="getAlertClass(alert.type)"></div>
            <div class="alert-text">{{ alert.title }}</div>
            <div class="alert-time">{{ alert.time }}</div>
          </div>
          <div v-if="realtimeAlerts.length === 0" class="empty-alert">
            <el-empty description="暂无实时告警" :image-size="60" />
          </div>
        </el-card>

        <!-- 无人机状态列表 -->
        <el-card class="info-card drone-list" shadow="never">
          <template #header>
            <div class="card-header">
              <span>无人机状态</span>
              <el-input v-model="droneSearch" placeholder="搜索无人机" size="small" :prefix-icon="Search" style="width: 140px" />
            </div>
          </template>
          <div class="drone-status-list">
            <div 
              v-for="drone in filteredDrones" 
              :key="drone.uavCode" 
              class="drone-status-item" 
              :class="{ active: selectedDrone?.uavCode === drone.uavCode }"
              @click="selectDrone(drone)"
            >
              <div class="drone-header">
                <span class="drone-code">{{ drone.uavCode }}</span>
                <el-tag :type="getStatusType(drone.status)" size="small" effect="light">{{ getStatusText(drone.status) }}</el-tag>
              </div>
              <div class="drone-info">
                <span>电:{{ Math.round(drone.battery) }}%</span>
                <span>高:{{ Math.round(drone.height) }}m</span>
                <span>速:{{ drone.speed }}m/s</span>
              </div>
              <el-progress :percentage="drone.battery" :stroke-width="4" :show-text="false" :color="getBatteryColor(drone.battery)" />
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Download, FullScreen, Close, VideoCamera, Search } from '@element-plus/icons-vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

// 修复 Leaflet 默认图标问题
delete L.Icon.Default.prototype._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
})

const props = defineProps({
  selectedTaskId: { type: Number, default: null }
})

const emit = defineEmits(['alert-triggered', 'update:selectedTaskId'])

// 创建本地副本
const localSelectedTaskId = ref(props.selectedTaskId)

watch(() => props.selectedTaskId, (newVal) => {
  localSelectedTaskId.value = newVal
})

watch(localSelectedTaskId, (newVal) => {
  emit('update:selectedTaskId', newVal)
})

// 视图模式
const viewMode = ref('map')
const isAutoRefresh = ref(true)
let refreshTimer = null

// 地图相关
const mapRef = ref(null)
let map = null
let markers = {}

// 数据
const activeTaskList = ref([
  { planId: 1, planNo: 'FP202405001', planName: '电力巡检-江宁线', uavCode: 'UAV-001' },
  { planId: 2, planNo: 'FP202405002', planName: '航拍测绘-滨湖区', uavCode: 'UAV-003' },
  { planId: 3, planNo: 'FP202405003', planName: '物流配送-园区线', uavCode: 'UAV-005' }
])

const realTimeData = ref([
  { planNo: 'FP202405001', planName: '电力巡检-江宁线', uavCode: 'UAV-001', longitude: 118.7674, latitude: 31.9678, height: 120.5, speed: 5.2, battery: 65, signalStrength: -52, status: 'normal' },
  { planNo: 'FP202405002', planName: '航拍测绘-滨湖区', uavCode: 'UAV-003', longitude: 120.3017, latitude: 31.5504, height: 85.3, speed: 3.8, battery: 42, signalStrength: -68, status: 'low_battery' },
  { planNo: 'FP202405003', planName: '物流配送-园区线', uavCode: 'UAV-005', longitude: 120.7412, latitude: 31.3296, height: 52.0, speed: 7.5, battery: 88, signalStrength: -45, status: 'normal' }
])

const selectedDrone = ref(null)
const droneSearch = ref('')

// 实时告警
const realtimeAlerts = ref([])

// 统计数据
const onlineCount = computed(() => realTimeData.value.length)
const todayAlertCount = ref(3)
const avgHeight = computed(() => {
  if (realTimeData.value.length === 0) return 0
  const sum = realTimeData.value.reduce((acc, cur) => acc + cur.height, 0)
  return Math.round(sum / realTimeData.value.length)
})

const filteredDrones = computed(() => {
  if (!droneSearch.value) return realTimeData.value
  return realTimeData.value.filter(d => d.uavCode.toLowerCase().includes(droneSearch.value.toLowerCase()))
})

// 状态映射
const getStatusType = (status) => {
  const types = { normal: 'success', low_battery: 'danger', signal_weak: 'warning', out_of_area: 'danger', abnormal: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { normal: '正常', low_battery: '低电量', signal_weak: '信号弱', out_of_area: '超区域', abnormal: '异常' }
  return texts[status] || status
}

const getBatteryColor = (battery) => {
  if (battery >= 60) return '#10b981'
  if (battery >= 30) return '#f59e0b'
  return '#ef4444'
}

const getAlertClass = (type) => {
  const classes = { low_battery: 'alert-battery', signal_weak: 'alert-signal', out_of_area: 'alert-area' }
  return classes[type] || 'alert-default'
}

// 获取无人机对应的Marker颜色
const getMarkerColor = (status) => {
  if (status === 'normal') return '#10b981'
  if (status === 'low_battery') return '#f59e0b'
  return '#ef4444'
}

// 创建自定义图标
const createCustomIcon = (color) => {
  return L.divIcon({
    html: `
      <div style="
        background-color: ${color};
        width: 28px;
        height: 28px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        border: 2px solid white;
        box-shadow: 0 2px 6px rgba(0,0,0,0.3);
        font-size: 12px;
        font-weight: bold;
        color: white;
      ">
        ✈
      </div>
    `,
    iconSize: [28, 28],
    iconAnchor: [14, 14],
    popupAnchor: [0, -14]
  })
}

// 初始化地图
const initMap = async () => {
  await nextTick()
  const container = document.getElementById('monitor-map')
  if (container && !map) {
    map = L.map('monitor-map').setView([32.06, 118.78], 10)
    
    L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OSM</a> &copy; CartoDB',
      subdomains: 'abcd',
      maxZoom: 19,
      minZoom: 3
    }).addTo(map)
    
    L.control.scale({ metric: true, imperial: false }).addTo(map)
  }
}

// 更新地图上的标记
const updateMarkers = () => {
  if (!map) return
  
  Object.values(markers).forEach(marker => {
    if (marker) map.removeLayer(marker)
  })
  markers = {}
  
  realTimeData.value.forEach(drone => {
    const color = getMarkerColor(drone.status)
    const icon = createCustomIcon(color)
    
    const marker = L.marker([drone.latitude, drone.longitude], { icon })
      .bindPopup(`
        <div style="min-width: 160px;">
          <strong>${drone.uavCode}</strong><br/>
          <span>计划: ${drone.planNo}</span><br/>
          <span>高度: ${Math.round(drone.height)}m</span><br/>
          <span>速度: ${drone.speed}m/s</span><br/>
          <span>电量: ${Math.round(drone.battery)}%</span><br/>
          <span>状态: ${getStatusText(drone.status)}</span>
        </div>
      `)
      .on('click', () => {
        selectDrone(drone)
      })
      .addTo(map)
    
    markers[drone.uavCode] = marker
  })
}

// 模拟数据更新
const updateMockData = () => {
  realTimeData.value = realTimeData.value.map(drone => ({
    ...drone,
    longitude: drone.longitude + (Math.random() - 0.5) * 0.01,
    latitude: drone.latitude + (Math.random() - 0.5) * 0.01,
    height: Math.max(0, drone.height + (Math.random() - 0.5) * 2),
    battery: Math.max(0, Math.min(100, drone.battery + (Math.random() - 0.5) * 0.5)),
    status: drone.battery < 20 ? 'low_battery' : (Math.random() > 0.95 ? 'signal_weak' : 'normal')
  }))
  
  if (viewMode.value === 'map' && map) {
    updateMarkers()
  }
  
  if (Math.random() > 0.9) {
    const randomDrone = realTimeData.value[Math.floor(Math.random() * realTimeData.value.length)]
    const newAlert = {
      id: Date.now(),
      title: `${randomDrone.uavCode} ${randomDrone.battery < 20 ? '电量过低' : '信号异常'}`,
      type: randomDrone.battery < 20 ? 'low_battery' : 'signal_weak',
      time: new Date().toLocaleTimeString()
    }
    realtimeAlerts.value.unshift(newAlert)
    if (realtimeAlerts.value.length > 20) realtimeAlerts.value = realtimeAlerts.value.slice(0, 20)
    emit('alert-triggered', newAlert)
  }
}

// 自动刷新
const toggleAutoRefresh = () => {
  isAutoRefresh.value = !isAutoRefresh.value
  if (isAutoRefresh.value) {
    startAutoRefresh()
  } else {
    if (refreshTimer) clearInterval(refreshTimer)
  }
}

const startAutoRefresh = () => {
  if (refreshTimer) clearInterval(refreshTimer)
  refreshTimer = setInterval(() => {
    if (isAutoRefresh.value) updateMockData()
  }, 3000)
}

// 选择无人机
const selectDrone = (drone) => {
  selectedDrone.value = drone
}

// 表格行选中处理（列表模式）
const handleTableRowSelect = (row) => {
  if (row) {
    selectDrone(row)
  }
}

// 聚焦无人机
const focusOnDrone = (drone) => {
  selectDrone(drone)
  
  if (viewMode.value === 'map' && map) {
    map.setView([drone.latitude, drone.longitude], 15)
    if (markers[drone.uavCode]) {
      markers[drone.uavCode].openPopup()
    }
  } else if (viewMode.value === 'list') {
    // 列表模式下，显示提示并滚动到对应行
    ElMessage.info(`已选中 ${drone.uavCode}`)
  }
}

// 导出数据
const exportData = () => {
  ElMessage.success('数据导出中...')
}

// 全屏切换
const toggleFullscreen = () => {
  const elem = document.documentElement
  if (!document.fullscreenElement) {
    elem.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

// 监听视图模式切换
watch(viewMode, (newVal) => {
  if (newVal === 'map') {
    nextTick(() => {
      if (!map) {
        initMap()
        setTimeout(() => updateMarkers(), 200)
      } else {
        setTimeout(() => {
          map.invalidateSize()
          updateMarkers()
        }, 100)
      }
    })
  }
})

// 监听选择任务变化
watch(localSelectedTaskId, (val) => {
  if (val && activeTaskList.value.find(t => t.planId === val)) {
    const task = activeTaskList.value.find(t => t.planId === val)
    const droneData = realTimeData.value.find(d => d.planNo === task.planNo)
    if (droneData) focusOnDrone(droneData)
  }
})

onMounted(() => {
  startAutoRefresh()
  initMap()
  setTimeout(() => {
    if (map) updateMarkers()
  }, 300)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
  if (map) {
    map.remove()
    map = null
  }
})
</script>

<style scoped>
.real-time-monitor {
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
}

/* 顶部工具栏 - 垂直居中对齐 */
.monitor-toolbar {
  background: white;
  border-radius: 16px;
  padding: 12px 20px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  min-height: 56px;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.toolbar-left .el-select {
  vertical-align: middle;
}

.monitor-content {
  flex: 1;
  display: flex;
  gap: 20px;
  min-height: 0;
}

.map-container {
  flex: 1;
  position: relative;
  background: #f1f5f9;
  border-radius: 16px;
  overflow: hidden;
}

.map-wrapper {
  width: 100%;
  height: 100%;
}

.map-wrapper :deep(.leaflet-container) {
  height: 100%;
  width: 100%;
  z-index: 1;
}

/* 地图图例 */
.map-legend {
  position: absolute;
  bottom: 20px;
  left: 20px;
  background: rgba(255, 255, 255, 0.95);
  padding: 10px 15px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  font-size: 12px;
  z-index: 10;
}

.legend-title {
  font-weight: bold;
  margin-bottom: 6px;
  border-bottom: 1px solid #e2e8f0;
  padding-bottom: 4px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-dot.normal { background: #10b981; }
.legend-dot.warning { background: #f59e0b; }
.legend-dot.danger { background: #ef4444; }

.list-container {
  flex: 1;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  padding: 16px;
}

.monitor-table {
  width: 100%;
}

/* 无人机详情面板 */
.drone-detail-panel {
  position: absolute;
  bottom: 20px;
  right: 20px;
  width: 280px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
  overflow: hidden;
  z-index: 20;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
}

.drone-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-body {
  padding: 16px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.info-row .label {
  color: #64748b;
  font-size: 13px;
}

.info-row .value {
  font-weight: 500;
  color: #1e293b;
}

.battery-bar {
  width: 120px;
}

/* 右侧信息面板 */
.info-panel {
  width: 300px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow-y: auto;
}

.info-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.info-card :deep(.el-card__header) {
  padding: 12px 16px;
  border-bottom: 1px solid #f1f5f9;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1e293b;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 12px;
  color: #64748b;
  display: block;
  margin-bottom: 4px;
}

.stat-number {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
}

.alert-list {
  max-height: 300px;
  overflow-y: auto;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid #f1f5f9;
}

.alert-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.alert-dot.alert-battery { background: #ef4444; }
.alert-dot.alert-signal { background: #f59e0b; }
.alert-dot.alert-area { background: #3b82f6; }

.alert-text {
  flex: 1;
  font-size: 12px;
  color: #475569;
}

.alert-time {
  font-size: 10px;
  color: #94a3b8;
}

.empty-alert {
  padding: 20px;
}

/* 无人机状态列表 */
.drone-status-list {
  max-height: 300px;
  overflow-y: auto;
}

.drone-status-item {
  padding: 10px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background 0.2s;
}

.drone-status-item:hover {
  background: #f8fafc;
}

.drone-status-item.active {
  background: #eff6ff;
  border-left: 3px solid #3b82f6;
}

.drone-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.drone-code {
  font-weight: 600;
  font-size: 13px;
}

.drone-info {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: #64748b;
  margin-bottom: 8px;
}
</style>