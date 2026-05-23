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
          <div class="area-input-row">
            <el-input v-model="airspaceForm.area" type="textarea" :rows="3" placeholder="请输入或粘贴飞行区域 WKT" />
            <el-button class="map-picker-btn" @click="openMapPicker">
              <el-icon><MapLocation /></el-icon>
            </el-button>
          </div>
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

      <el-table v-if="airspaceResult?.conflicts?.length" :data="airspaceResult.conflicts" stripe style="width: 100%; margin-top: 16px">
        <el-table-column prop="zoneId" label="禁飞区ID" width="100" />
        <el-table-column prop="zoneName" label="禁飞区名称" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-card>

    <el-dialog
      v-model="mapDialogVisible"
      title="选择校验区域"
      width="860px"
      class="map-dialog"
      append-to-body
      @opened="initMap"
      @closed="handleMapClosed"
    >
      <div class="map-picker-layout">
        <div class="map-toolbar">
          <span>在地图上依次点击区域边界点，至少选择 3 个点。</span>
          <div class="map-actions">
            <el-button size="small" @click="clearMapPoints">清空</el-button>
            <el-button size="small" type="primary" :disabled="mapPoints.length < 3" @click="confirmMapArea">
              使用该区域
            </el-button>
          </div>
        </div>

        <div ref="mapRef" class="area-map"></div>

        <div class="point-summary">
          <span>已选点位：{{ mapPoints.length }}</span>
          <span v-if="mapPoints.length >= 3">{{ previewWkt }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, ref } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { MapLocation } from '@element-plus/icons-vue'

const props = defineProps({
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

const mapRef = ref(null)
const mapDialogVisible = ref(false)
const mapPoints = ref([])
const previewWkt = ref('')

let mapInstance = null
let areaLayer = null
let pointLayer = null

const openMapPicker = () => {
  mapDialogVisible.value = true
}

const formatCoord = (value) => Number(value.toFixed(6)).toString()

const buildWkt = () => {
  if (mapPoints.value.length < 3) return ''

  const points = [...mapPoints.value]
  const first = points[0]
  const last = points[points.length - 1]

  if (first.lat !== last.lat || first.lng !== last.lng) {
    points.push(first)
  }

  const coords = points.map((point) => `${formatCoord(point.lng)} ${formatCoord(point.lat)}`).join(', ')
  return `POLYGON((${coords}))`
}

const refreshPreview = () => {
  previewWkt.value = buildWkt()
}

const redrawArea = () => {
  if (!mapInstance) return

  if (areaLayer) {
    areaLayer.remove()
    areaLayer = null
  }

  if (pointLayer) {
    pointLayer.remove()
    pointLayer = null
  }

  pointLayer = L.layerGroup(
    mapPoints.value.map((point, index) =>
      L.circleMarker([point.lat, point.lng], {
        radius: 6,
        color: '#2563eb',
        fillColor: '#3b82f6',
        fillOpacity: 0.9
      }).bindTooltip(String(index + 1), {
        permanent: true,
        direction: 'top',
        offset: [0, -6]
      })
    )
  ).addTo(mapInstance)

  if (mapPoints.value.length >= 2) {
    const latLngs = mapPoints.value.map((point) => [point.lat, point.lng])

    areaLayer = mapPoints.value.length >= 3
      ? L.polygon(latLngs, {
          color: '#2563eb',
          fillColor: '#60a5fa',
          fillOpacity: 0.22,
          weight: 2
        })
      : L.polyline(latLngs, {
          color: '#2563eb',
          weight: 2
        })

    areaLayer.addTo(mapInstance)
  }

  refreshPreview()
}

const initMap = async () => {
  await nextTick()

  if (!mapRef.value) return

  if (!mapInstance) {
    mapInstance = L.map(mapRef.value, {
      zoomControl: true
    }).setView([32.0603, 118.7969], 11)

    L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', {
      subdomains: ['1', '2', '3', '4'],
      maxZoom: 19,
      attribution: '&copy; 高德地图'
    }).addTo(mapInstance)

    mapInstance.on('click', (event) => {
      mapPoints.value.push({
        lat: event.latlng.lat,
        lng: event.latlng.lng
      })
      redrawArea()
    })
  }

  setTimeout(() => {
    mapInstance.invalidateSize()
  }, 0)
}

const clearMapPoints = () => {
  mapPoints.value = []
  redrawArea()
}

const confirmMapArea = () => {
  const wkt = buildWkt()

  if (!wkt) return

  props.airspaceForm.area = wkt
  mapDialogVisible.value = false
}

const handleMapClosed = () => {
  clearMapPoints()
}

onBeforeUnmount(() => {
  if (mapInstance) {
    mapInstance.remove()
    mapInstance = null
  }
})
</script>

<style scoped>
.airspace-page {
  max-width: 960px;
  margin: 0 auto;
}

.card-header {
  font-weight: 700;
}

.area-input-row {
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 44px;
  gap: 8px;
  align-items: stretch;
}

.map-picker-btn {
  width: 44px;
  min-height: 76px;
  padding: 0;
}

.map-picker-layout {
  display: grid;
  gap: 12px;
}

.map-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  color: #334155;
  font-size: 14px;
}

.map-actions {
  display: inline-flex;
  gap: 8px;
  flex-shrink: 0;
}

.area-map {
  height: 460px;
  overflow: hidden;
  border-radius: 16px;
  border: 1px solid #dbeafe;
}

.point-summary {
  min-height: 36px;
  display: grid;
  gap: 6px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #f8fafc;
  color: #334155;
  font-size: 13px;
  word-break: break-all;
}

.map-dialog :deep(.el-dialog) {
  border-radius: 18px;
}

.map-dialog :deep(.el-dialog__body) {
  padding-top: 12px;
}
</style>
