<template>
  <div class="no-fly-zone-management">
    <!-- 筛选栏 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-form :inline="true" :model="filters" @submit.prevent>
          <el-form-item label="区域编号">
            <el-input v-model="filters.zoneCode" placeholder="请输入编号" clearable style="width: 150px" @clear="searchZones" />
          </el-form-item>
          <el-form-item label="区域名称">
            <el-input v-model="filters.zoneName" placeholder="请输入名称" clearable style="width: 150px" @clear="searchZones" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchZones">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="resetFilters">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
            <el-button type="success" @click="showCreateDialog">
              <el-icon><Plus /></el-icon>
              新增禁飞区
            </el-button>
            <el-button @click="showImportDialog">
              <el-icon><Upload /></el-icon>
              导入KML
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 禁飞区列表 -->
    <el-card class="zone-list-card" shadow="never">
      <el-table :data="zoneList" stripe v-loading="loading" class="zone-table">
        <el-table-column prop="zoneCode" label="区域编号" width="120" />
        <el-table-column prop="zoneName" label="区域名称" min-width="160" />
        <el-table-column label="区域类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getZoneTypeTag(row.zoneType)" size="small">
              {{ getZoneTypeText(row.zoneType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="高度范围" width="140">
          <template #default="{ row }">
            <span>{{ row.minAltitude ?? '-' }} ~ {{ row.maxAltitude ?? '-' }} 米</span>
          </template>
        </el-table-column>
        <el-table-column label="区域坐标" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.area" class="area-preview">{{ formatAreaPreview(row.area) }}</span>
            <el-tag v-else type="danger" size="small" effect="plain">未设置</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="editZone(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link size="small"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" link size="small" @click="deleteZone(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="880px"
      :close-on-click-modal="false"
      class="modern-dialog zone-dialog"
      @closed="destroyMap"
    >
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 基本信息 Tab -->
        <el-tab-pane label="基本信息" name="info">
          <el-form :model="zoneForm" :rules="formRules" ref="formRef" label-width="100px">
            <el-form-item label="区域编号" prop="zoneCode">
              <el-input v-model="zoneForm.zoneCode" placeholder="请输入区域编号" />
            </el-form-item>
            <el-form-item label="区域名称" prop="zoneName">
              <el-input v-model="zoneForm.zoneName" placeholder="请输入区域名称" />
            </el-form-item>
            <el-form-item label="区域类型" prop="zoneType">
              <el-select v-model="zoneForm.zoneType" placeholder="请选择类型" style="width: 100%">
                <el-option label="永久禁飞区" :value="0" />
                <el-option label="临时禁飞区" :value="1" />
                <el-option label="事件触发" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item label="最低高度" prop="minAltitude">
              <el-input-number v-model="zoneForm.minAltitude" :min="0" :max="10000" style="width: 100%" />
              <span style="margin-left: 8px">米</span>
            </el-form-item>
            <el-form-item label="最高高度" prop="maxAltitude">
              <el-input-number v-model="zoneForm.maxAltitude" :min="0" :max="10000" style="width: 100%" />
              <span style="margin-left: 8px">米</span>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="zoneForm.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model="zoneForm.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 区域绘制 Tab -->
        <el-tab-pane label="绘制区域" name="map">
          <div class="map-draw-container">
            <div class="map-toolbar">
              <div class="toolbar-left">
                <el-tag type="info" effect="plain" class="draw-status">
                  {{ drawingStatus }}
                </el-tag>
                <span v-if="points.length > 0" class="point-count">
                  已标记 {{ points.length }} 个顶点
                </span>
              </div>
              <div class="toolbar-right">
                <el-button size="small" @click="undoLastPoint" :disabled="points.length === 0">
                  <el-icon><Back /></el-icon> 撤销
                </el-button>
                <el-button size="small" @click="clearAllPoints" :disabled="points.length === 0">
                  <el-icon><Delete /></el-icon> 清空
                </el-button>
              </div>
            </div>
            <div ref="mapContainerRef" class="map-container"></div>
            <div class="map-hint">
              <el-icon><InfoFilled /></el-icon>
              <span>在地图上依次点击来绘制禁飞区多边形区域。至少需要标记 3 个顶点。</span>
            </div>
            <!-- WKT 预览 -->
            <div v-if="zoneForm.area" class="wkt-preview">
              <span class="wkt-label">WKT：</span>
              <code>{{ zoneForm.area }}</code>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitZone">确认</el-button>
      </template>
    </el-dialog>

    <!-- KML导入弹窗 -->
    <el-dialog
      v-model="importDialogVisible"
      title="导入KML禁飞区"
      width="500px"
      :close-on-click-modal="false"
      class="modern-dialog"
    >
      <el-form label-width="120px">
        <el-form-item label="管控区文件">
          <el-upload
            ref="controlUploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".kml,.kmz"
            @change="handleControlFileChange"
          >
            <el-button type="primary"><el-icon><Upload /></el-icon>选择文件</el-button>
            <template #tip>
              <span style="color: #94a3b8; font-size: 12px;">请上传KML格式的管控区文件</span>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="限飞区文件">
          <el-upload
            ref="limitedUploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".kml,.kmz"
            @change="handleLimitedFileChange"
          >
            <el-button type="primary"><el-icon><Upload /></el-icon>选择文件</el-button>
            <template #tip>
              <span style="color: #94a3b8; font-size: 12px;">请上传KML格式的限飞区文件</span>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="importing" @click="submitImport">开始导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshLeft, Plus, Upload, Back, Delete, InfoFilled } from '@element-plus/icons-vue'
import { listNoFlyZones, createNoFlyZone, updateNoFlyZone, deleteNoFlyZone, importNoFlyZones } from '@/api/admin'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

// 修复 Leaflet 默认图标
delete L.Icon.Default.prototype._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png'
})

const loading = ref(false)
const submitting = ref(false)
const importing = ref(false)
const dialogVisible = ref(false)
const importDialogVisible = ref(false)
const dialogTitle = ref('新增禁飞区')
const isAdd = ref(true)
const formRef = ref(null)
const controlUploadRef = ref(null)
const limitedUploadRef = ref(null)
const controlFile = ref(null)
const limitedFile = ref(null)
const activeTab = ref('info')

// 地图相关
const mapContainerRef = ref(null)
let mapInstance = null
let drawnPolygon = null
let markerLayer = null
const points = ref([])

// 默认视图中心（南京）
const defaultCenter = [32.06, 118.78]
const defaultZoom = 10

// 筛选条件
const filters = reactive({
  zoneCode: '',
  zoneName: ''
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

const zoneList = ref([])

// 表单
const zoneForm = reactive({
  zoneId: null,
  zoneCode: '',
  zoneName: '',
  zoneType: 0,
  minAltitude: 0,
  maxAltitude: 1000,
  status: 1,
  remark: '',
  area: ''
})

// 表单验证规则
const formRules = {
  zoneCode: [{ required: true, message: '请输入区域编号', trigger: 'blur' }],
  zoneName: [{ required: true, message: '请输入区域名称', trigger: 'blur' }]
}

// 绘制状态
const drawingStatus = computed(() => {
  if (points.value.length === 0) return '点击地图开始绘制禁飞区'
  if (points.value.length < 3) return `已标记 ${points.value.length}/3 个顶点，继续点击`
  return '禁飞区多边形已闭合'
})

// 格式化区域简览
const formatAreaPreview = (wkt) => {
  if (!wkt) return '未设置'
  const match = wkt.match(/\(\(([^)]+)\)\)/)
  if (match) {
    const coords = match[1].split(',')
    return `${coords.length} 个顶点`
  }
  return '已设置'
}

// ==================== 地图方法 ====================

// 初始化地图
const initMap = () => {
  if (mapInstance) return

  nextTick(() => {
    const container = mapContainerRef.value
    if (!container) return

    mapInstance = L.map(container, {
      center: defaultCenter,
      zoom: defaultZoom,
      zoomControl: true
    })

    L.tileLayer('https://{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', {
      attribution: '&copy; 高德地图',
      maxZoom: 18,
      subdomains: ['webrd01', 'webrd02', 'webrd03', 'webrd04']
    }).addTo(mapInstance)

    L.control.scale({ metric: true, imperial: false }).addTo(mapInstance)

    markerLayer = L.layerGroup().addTo(mapInstance)

    mapInstance.on('click', onMapClick)

    // 如果已有 area 数据，加载到地图
    if (zoneForm.area) {
      loadAreaToMap(zoneForm.area)
    }

    setTimeout(() => {
      mapInstance.invalidateSize()
    }, 300)
  })
}

// 销毁地图
const destroyMap = () => {
  points.value = []
  drawnPolygon = null
  if (mapInstance) {
    mapInstance.off('click', onMapClick)
    mapInstance.remove()
    mapInstance = null
  }
  markerLayer = null
}

// 地图点击事件
const onMapClick = (e) => {
  const { lat, lng } = e.latlng
  points.value.push([lat, lng])
  updateMapDisplay()
}

// 撤销上一个点
const undoLastPoint = () => {
  if (points.value.length === 0) return
  points.value.pop()
  updateMapDisplay()
}

// 清空所有点
const clearAllPoints = () => {
  points.value = []
  updateMapDisplay()
  zoneForm.area = ''
}

// 更新地图显示
const updateMapDisplay = () => {
  if (!markerLayer) return

  markerLayer.clearLayers()

  if (points.value.length === 0) {
    if (drawnPolygon) {
      mapInstance.removeLayer(drawnPolygon)
      drawnPolygon = null
    }
    return
  }

  // 添加标记点
  points.value.forEach((point, index) => {
    const marker = L.marker(point, {
      icon: L.divIcon({
        className: 'point-marker',
        html: `<div class="point-marker-inner">${index + 1}</div>`,
        iconSize: [24, 24],
        iconAnchor: [12, 12]
      })
    })
    marker.bindTooltip(`${index + 1}`, { permanent: true, direction: 'top', offset: [0, -14] })
    markerLayer.addLayer(marker)
  })

  // 绘制多边形
  if (drawnPolygon) {
    mapInstance.removeLayer(drawnPolygon)
  }

  if (points.value.length >= 2) {
    const latlngs = points.value.map(p => [p[0], p[1]])
    const color = points.value.length >= 3 ? '#ef4444' : '#f59e0b'
    drawnPolygon = L.polygon(latlngs, {
      color: color,
      weight: 2,
      fillColor: '#ef4444',
      fillOpacity: 0.15
    }).addTo(mapInstance)

    // 如果未闭合，使用折线预览
    if (points.value.length < 3) {
      drawnPolygon = L.polyline(latlngs, {
        color: '#f59e0b',
        weight: 2,
        dashArray: '5, 10'
      }).addTo(mapInstance)
    }

    mapInstance.fitBounds(drawnPolygon.getBounds().pad(0.3))
  }

  // 更新 area 字段
  if (points.value.length >= 3) {
    zoneForm.area = pointsToWkt(points.value)
  } else {
    zoneForm.area = ''
  }
}

// 将坐标点转换为 WKT 格式
const pointsToWkt = (pts) => {
  const coordStr = pts.map(p => `${p[1]} ${p[0]}`).join(', ')
  return `POLYGON((${coordStr}, ${pts[0][1]} ${pts[0][0]}))`
}

// 将 WKT 解析为坐标点并加载到地图
const loadAreaToMap = (wkt) => {
  if (!wkt) return
  try {
    const match = wkt.match(/\(\(([^)]+)\)\)/)
    if (!match) return
    const coordPairs = match[1].split(',').map(s => s.trim())
    const pts = coordPairs.map(pair => {
      const [lng, lat] = pair.split(' ').map(Number)
      return [lat, lng]
    })
    // 去掉最后一个重复的点（闭合点）
    if (pts.length > 0) {
      const last = pts[pts.length - 1]
      const first = pts[0]
      if (Math.abs(last[0] - first[0]) < 0.0001 && Math.abs(last[1] - first[1]) < 0.0001) {
        pts.pop()
      }
    }
    points.value = pts
    updateMapDisplay()
  } catch (e) {
    console.error('解析WKT失败:', e)
  }
}

// ==================== 业务方法 ====================

// 加载禁飞区列表
const loadZones = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (filters.zoneCode) params.zoneCode = filters.zoneCode
    if (filters.zoneName) params.zoneName = filters.zoneName

    const data = await listNoFlyZones(params)
    if (data) {
      zoneList.value = data.records || []
      pagination.total = data.total || 0
    } else {
      zoneList.value = []
      pagination.total = 0
    }
  } catch (e) {
    ElMessage.error(e.message || '加载禁飞区列表失败')
    zoneList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 搜索
const searchZones = () => {
  pagination.pageNum = 1
  loadZones()
}

// 重置筛选
const resetFilters = () => {
  filters.zoneCode = ''
  filters.zoneName = ''
  pagination.pageNum = 1
  loadZones()
}

// 区域类型映射
const getZoneTypeText = (type) => {
  const map = { 0: '永久禁飞区', 1: '临时禁飞区', 2: '事件触发' }
  return map[type] ?? '未知'
}

const getZoneTypeTag = (type) => {
  const map = { 0: 'danger', 1: 'warning', 2: 'info' }
  return map[type] ?? 'info'
}

// 显示创建弹窗
const showCreateDialog = () => {
  isAdd.value = true
  dialogTitle.value = '新增禁飞区'
  activeTab.value = 'info'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const editZone = (row) => {
  isAdd.value = false
  dialogTitle.value = '编辑禁飞区'
  activeTab.value = 'info'
  Object.assign(zoneForm, {
    zoneId: row.zoneId,
    zoneCode: row.zoneCode,
    zoneName: row.zoneName,
    zoneType: row.zoneType,
    minAltitude: row.minAltitude ?? 0,
    maxAltitude: row.maxAltitude ?? 1000,
    status: row.status,
    remark: row.remark || '',
    area: row.area || ''
  })
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  zoneForm.zoneId = null
  zoneForm.zoneCode = ''
  zoneForm.zoneName = ''
  zoneForm.zoneType = 0
  zoneForm.minAltitude = 0
  zoneForm.maxAltitude = 1000
  zoneForm.status = 1
  zoneForm.remark = ''
  zoneForm.area = ''
  points.value = []
  destroyMap()
}

// 提交
const submitZone = async () => {
  await formRef.value?.validate()

  // 检查区域是否已绘制
  if (!zoneForm.area && points.value.length < 3) {
    ElMessage.warning('请先在"绘制区域"标签页中在地图上标记禁飞区（至少3个顶点）')
    activeTab.value = 'map'
    return
  }

  // 确保 area 已更新
  if (!zoneForm.area && points.value.length >= 3) {
    zoneForm.area = pointsToWkt(points.value)
  }

  submitting.value = true
  try {
    const data = {
      zoneCode: zoneForm.zoneCode,
      zoneName: zoneForm.zoneName,
      zoneType: zoneForm.zoneType,
      minAltitude: zoneForm.minAltitude,
      maxAltitude: zoneForm.maxAltitude,
      status: zoneForm.status,
      remark: zoneForm.remark,
      area: zoneForm.area
    }

    if (isAdd.value) {
      await createNoFlyZone(data)
      ElMessage.success('禁飞区创建成功')
    } else {
      data.zoneId = zoneForm.zoneId
      await updateNoFlyZone(data)
      ElMessage.success('禁飞区更新成功')
    }
    dialogVisible.value = false
    loadZones()
  } catch (e) {
    ElMessage.error(e.message || (isAdd.value ? '创建失败' : '更新失败'))
  } finally {
    submitting.value = false
  }
}

// 切换状态
const toggleStatus = (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const label = newStatus === 1 ? '启用' : '停用'
  ElMessageBox.confirm(`确定要${label}禁飞区 "${row.zoneName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await updateNoFlyZone({
        zoneId: row.zoneId,
        zoneCode: row.zoneCode,
        zoneName: row.zoneName,
        zoneType: row.zoneType,
        minAltitude: row.minAltitude,
        maxAltitude: row.maxAltitude,
        status: newStatus,
        remark: row.remark
      })
      ElMessage.success(`禁飞区已${label}`)
      loadZones()
    } catch (e) {
      ElMessage.error(e.message || `${label}失败`)
    }
  })
}

// 删除
const deleteZone = (row) => {
  ElMessageBox.confirm(`确定要删除禁飞区 "${row.zoneName}" 吗？此操作不可恢复！`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'error'
  }).then(async () => {
    try {
      await deleteNoFlyZone(row.zoneId)
      ElMessage.success('禁飞区已删除')
      loadZones()
    } catch (e) {
      ElMessage.error(e.message || '删除失败')
    }
  })
}

// KML导入
const showImportDialog = () => {
  controlFile.value = null
  limitedFile.value = null
  importDialogVisible.value = true
}

const handleControlFileChange = (file) => {
  controlFile.value = file.raw
}

const handleLimitedFileChange = (file) => {
  limitedFile.value = file.raw
}

const submitImport = async () => {
  if (!controlFile.value && !limitedFile.value) {
    ElMessage.warning('请至少上传一个KML文件')
    return
  }

  importing.value = true
  try {
    const formData = new FormData()
    if (controlFile.value) {
      formData.append('controlZoneFile', controlFile.value)
    }
    if (limitedFile.value) {
      formData.append('limitedZoneFile', limitedFile.value)
    }

    const result = await importNoFlyZones(formData)
    ElMessage.success(`导入完成：成功 ${result.successCount} 条，失败 ${result.failCount} 条`)
    if (result.errors?.length > 0) {
      console.warn('KML导入错误:', result.errors)
    }
    importDialogVisible.value = false
    loadZones()
  } catch (e) {
    ElMessage.error(e.message || '导入失败')
  } finally {
    importing.value = false
  }
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.pageNum = 1
  loadZones()
}

const handlePageChange = (val) => {
  pagination.pageNum = val
  loadZones()
}

// 监听对话框打开后初始化地图
watch(dialogVisible, (val) => {
  if (val) {
    // 对话框打开时，如果地图 tab 是激活的，直接初始化
    if (activeTab.value === 'map') {
      nextTick(() => {
        setTimeout(() => initMap(), 500)
      })
    }
  } else {
    destroyMap()
  }
})

// 切换到地图标签页时初始化地图
watch(activeTab, (val) => {
  if (val === 'map' && dialogVisible.value) {
    nextTick(() => {
      setTimeout(() => initMap(), 300)
    })
  }
})

onMounted(() => {
  loadZones()
})
</script>

<style scoped>
.no-fly-zone-management {
  padding: 0;
}

.filter-card {
  border-radius: 16px;
  margin-bottom: 20px;
  border: 1px solid #e2e8f0;
}

.filter-card :deep(.el-card__body) {
  padding: 16px;
}

.zone-list-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.zone-table :deep(.el-table__header th) {
  background: #f8fafc;
  color: #475569;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.area-preview {
  color: #64748b;
  font-size: 13px;
}

/* 弹窗样式 */
.zone-dialog :deep(.el-dialog__body) {
  padding: 0 20px 10px;
}

/* 地图绘制区 */
.map-draw-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.map-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f8fafc;
  border-radius: 8px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.toolbar-right {
  display: flex;
  gap: 8px;
}

.map-container {
  width: 100%;
  height: 400px;
  border-radius: 8px;
  border: 2px solid #e2e8f0;
  z-index: 1;
}

.map-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #94a3b8;
  font-size: 12px;
}

.draw-status {
  font-size: 12px;
}

.point-count {
  font-size: 13px;
  color: #475569;
  font-weight: 500;
}

.wkt-preview {
  padding: 8px 12px;
  background: #1e293b;
  border-radius: 8px;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.wkt-label {
  color: #94a3b8;
  font-size: 12px;
  white-space: nowrap;
}

.wkt-preview code {
  color: #22c55e;
  font-size: 12px;
  word-break: break-all;
  line-height: 1.5;
}

/* 地图顶点标记样式 */
:deep(.point-marker) {
  background: none !important;
  border: none !important;
}

:deep(.point-marker-inner) {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #3b82f6;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  border: 2px solid white;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
}
</style>
