<template>
  <div class="create-plan-page">
    <el-card class="plan-card">
      <template #header>
        <div class="card-header">
          <div>
            <span class="header-title">新建飞行计划</span>
            <p class="header-subtitle">按步骤填写关键信息，快速生成一份完整的任务计划。</p>
          </div>
          <div class="header-tip">建议先确认飞行区域和时间区间，再补充任务说明。</div>
        </div>
      </template>

      <div class="plan-layout">
        <section class="plan-panel plan-panel-primary">
          <div class="panel-title">
            <span>基础信息</span>
            <p>填写计划名称、类型、区域与执行时间。</p>
          </div>

          <el-form :model="planForm" label-position="top" class="plan-form">
            <div class="form-grid">
              <el-form-item label="计划名称">
                <el-input v-model="planForm.name" placeholder="请输入计划名称" />
              </el-form-item>
              <el-form-item label="任务类型">
                <el-select v-model="planForm.type" placeholder="请选择任务类型" style="width: 100%">
                  <el-option label="测绘" value="测绘" />
                  <el-option label="巡检" value="巡检" />
                  <el-option label="物流" value="物流" />
                  <el-option label="其它" value="其它" />
                </el-select>
              </el-form-item>
              <el-form-item label="飞行区域">
                <el-input v-model="planForm.area" placeholder="请输入飞行区域">
                  <template #append>
                    <el-button class="map-picker-btn" @click="openMapPicker">
                      <el-icon><MapLocation /></el-icon>
                    </el-button>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="飞行高度（米）">
                <el-input-number v-model="planForm.height" :min="1" :max="500" style="width: 100%" />
              </el-form-item>
              <el-form-item label="无人机ID">
                <el-select
                  v-model="planForm.uavId"
                  placeholder="请选择已绑定无人机"
                  style="width: 100%"
                  :disabled="!uavOptions.length"
                >
                  <el-option
                    v-for="item in uavOptions"
                    :key="item.uavId"
                    :label="`${item.uavId}: ${item.code || '-'}(${item.model || '-'})`"
                    :value="item.uavId"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="计划时间">
                <el-date-picker
                  v-model="planForm.time"
                  type="datetimerange"
                  range-separator="至"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  style="width: 100%"
                />
              </el-form-item>
            </div>

            <el-form-item label="任务描述">
              <el-input
                v-model="planForm.description"
                type="textarea"
                :rows="5"
                maxlength="500"
                show-word-limit
                placeholder="请输入任务描述，例如任务目标、注意事项和执行要求"
              />
            </el-form-item>

            <el-form-item class="action-row">
              <el-button native-type="button" type="primary" size="large" @click="$emit('submit-plan')">提交计划</el-button>
              <el-button native-type="button" size="large" @click="$emit('save-draft')">保存草稿</el-button>
            </el-form-item>
          </el-form>
        </section>

        <aside class="plan-panel plan-panel-side">
          <div class="panel-title">
            <span>填写提示</span>
            <p>让计划更完整，也更容易通过审批。</p>
          </div>
          <ul class="tips-list">
            <li>计划时间使用起止范围，确保飞行窗口更清晰。</li>
            <li>飞行区域尽量精确到区县或具体地标。</li>
            <li>任务描述里补充高度、航线或特殊限制更实用。</li>
          </ul>
        </aside>
      </div>
    </el-card>

    <el-dialog
      v-model="mapDialogVisible"
      title="选择飞行区域"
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
  planForm: {
    type: Object,
    default: () => ({})
  },
  uavOptions: {
    type: Array,
    default: () => []
  }
})

defineEmits(['submit-plan', 'save-draft'])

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

  const coords = points
    .map((point) => `${formatCoord(point.lng)} ${formatCoord(point.lat)}`)
    .join(', ')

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

  props.planForm.area = wkt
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
.create-plan-page {
  max-width: 1120px;
  margin: 0 auto;
}

.plan-card {
  border: none;
  border-radius: 24px;
  background:
    radial-gradient(circle at top left, rgba(102, 126, 234, 0.08), transparent 28%),
    radial-gradient(circle at top right, rgba(79, 172, 254, 0.08), transparent 26%),
    linear-gradient(180deg, #ffffff 0%, #f8fbff 100%);
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.08);
}

.plan-card :deep(.el-card__header) {
  padding: 24px 28px 0;
  border-bottom: none;
}

.plan-card :deep(.el-card__body) {
  padding: 24px 28px 28px;
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.header-title {
  display: block;
  font-size: 22px;
  line-height: 1.2;
  font-weight: 800;
  color: #0f172a;
}

.header-subtitle {
  margin: 8px 0 0;
  color: #64748b;
  font-size: 14px;
  line-height: 1.7;
}

.header-tip {
  padding: 12px 16px;
  border-radius: 16px;
  background: rgba(59, 130, 246, 0.08);
  color: #1d4ed8;
  font-size: 13px;
  line-height: 1.6;
  white-space: nowrap;
}

.plan-form {
  margin-top: 0;
}

.plan-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(280px, 0.9fr);
  gap: 20px;
}

.plan-panel {
  border-radius: 20px;
  padding: 22px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(148, 163, 184, 0.16);
}

.plan-panel-side {
  background: linear-gradient(180deg, rgba(239, 246, 255, 0.95) 0%, rgba(248, 251, 255, 0.95) 100%);
}

.panel-title {
  margin-bottom: 18px;
}

.panel-title span {
  display: block;
  color: #0f172a;
  font-size: 16px;
  font-weight: 800;
}

.panel-title p {
  margin: 6px 0 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.7;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 4px 16px;
}

.form-grid :deep(.el-form-item) {
  margin-bottom: 18px;
}

.action-row {
  margin-top: 8px;
}

.map-picker-btn {
  width: 42px;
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

.tips-list {
  margin: 0;
  padding-left: 18px;
  color: #334155;
  line-height: 1.9;
}

.tips-list li + li {
  margin-top: 10px;
}

@media (max-width: 1080px) {
  .plan-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .plan-card :deep(.el-card__header),
  .plan-card :deep(.el-card__body) {
    padding-left: 18px;
    padding-right: 18px;
  }

  .card-header {
    flex-direction: column;
  }

  .header-tip {
    white-space: normal;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .plan-panel {
    padding: 18px;
  }
}
</style>
