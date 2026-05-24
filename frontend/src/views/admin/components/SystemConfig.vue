<template>
  <div class="system-config">
    <el-row :gutter="24">
      <!-- 左侧：配置分组 -->
      <el-col :xs="24" :md="8">
        <el-card class="config-nav-card" shadow="hover">
          <div class="config-nav">
            <div
              v-for="group in configGroups"
              :key="group.key"
              class="config-nav-item"
              :class="{ active: activeGroup === group.key }"
              @click="activeGroup = group.key"
            >
              <div class="nav-icon" :class="group.iconClass">
                <el-icon><component :is="group.icon" /></el-icon>
              </div>
              <div class="nav-info">
                <div class="nav-name">{{ group.name }}</div>
                <div class="nav-desc">{{ group.desc }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：配置内容 -->
      <el-col :xs="24" :md="16">
        <el-card class="config-content-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <div class="header-icon" :class="currentGroup?.iconClass">
                  <el-icon><component :is="currentGroup?.icon" /></el-icon>
                </div>
                <div>
                  <div class="header-subtitle">{{ currentGroup?.name }}配置</div>
                  <div class="header-title">{{ currentGroup?.desc }}</div>
                </div>
              </div>
              <el-button type="primary" :loading="saving" @click="saveConfig">
                <el-icon><Check /></el-icon>
                保存配置
              </el-button>
            </div>
          </template>

          <!-- 系统参数配置 -->
          <div v-if="activeGroup === 'system'" class="config-form">
            <div class="config-section">
              <div class="section-title">基础设置</div>
              <div class="section-content">
                <el-form :model="systemConfig" label-width="140px" label-position="right">
                  <el-form-item label="系统名称">
                    <el-input v-model="systemConfig.systemName" placeholder="请输入系统名称" style="width: 300px" />
                  </el-form-item>
                  <el-form-item label="日期格式">
                    <el-select v-model="systemConfig.dateFormat" style="width: 180px">
                      <el-option label="YYYY-MM-DD" value="YYYY-MM-DD" />
                      <el-option label="YYYY/MM/DD" value="YYYY/MM/DD" />
                      <el-option label="DD/MM/YYYY" value="DD/MM/YYYY" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="时间格式">
                    <el-select v-model="systemConfig.timeFormat" style="width: 150px">
                      <el-option label="24小时制" value="24h" />
                      <el-option label="12小时制" value="12h" />
                    </el-select>
                  </el-form-item>
                </el-form>
              </div>
            </div>

            <div class="config-section">
              <div class="section-title">数据与接口</div>
              <div class="section-content">
                <el-form :model="systemConfig" label-width="140px" label-position="right">
                  <el-form-item label="数据保留时长">
                    <el-input-number v-model="systemConfig.dataRetention" :min="30" :max="365" />
                    <span style="margin-left: 8px">天</span>
                  </el-form-item>
                  <el-form-item label="接口超时时间">
                    <el-input-number v-model="systemConfig.apiTimeout" :min="3" :max="30" />
                    <span style="margin-left: 8px">秒</span>
                  </el-form-item>
                  <el-form-item label="批量导出上限">
                    <el-select v-model="systemConfig.exportLimit" style="width: 120px">
                      <el-option label="1000条" :value="1000" />
                      <el-option label="5000条" :value="5000" />
                      <el-option label="10000条" :value="10000" />
                      <el-option label="50000条" :value="50000" />
                    </el-select>
                    <span style="margin-left: 8px; color: #94a3b8; font-size: 12px;">单次导出最大记录数</span>
                  </el-form-item>
                </el-form>
              </div>
            </div>
          </div>

          <!-- 告警阈值配置 -->
          <div v-if="activeGroup === 'alert'" class="config-form">
            <div class="config-section">
              <div class="section-title">电量与信号告警</div>
              <div class="section-content">
                <el-form :model="alertConfig" label-width="160px" label-position="right">
                  <el-form-item label="低电量阈值">
                    <el-slider v-model="alertConfig.lowBattery" :min="10" :max="50" :step="5" show-stops />
                    <span style="margin-left: 12px">{{ alertConfig.lowBattery }}%</span>
                  </el-form-item>
                  <el-form-item label="紧急电量阈值">
                    <el-slider v-model="alertConfig.criticalBattery" :min="5" :max="50" :step="5" />
                    <span style="margin-left: 12px">{{ alertConfig.criticalBattery }}%</span>
                    <div style="color: #94a3b8; font-size: 12px;">低于此阈值触发紧急告警</div>
                  </el-form-item>
                  <el-form-item label="信号弱阈值">
                    <el-slider v-model="alertConfig.signalWeak" :min="-90" :max="-40" :step="5" show-stops />
                    <span style="margin-left: 12px">{{ alertConfig.signalWeak }} dB</span>
                  </el-form-item>
                  <el-form-item label="信号丢失阈值">
                    <el-input-number v-model="alertConfig.signalLossSeconds" :min="10" :max="60" />
                    <span style="margin-left: 8px">秒</span>
                    <span style="margin-left: 8px; color: #94a3b8; font-size: 12px;">持续无信号超过此时间触发告警</span>
                  </el-form-item>
                </el-form>
              </div>
            </div>

            <div class="config-section">
              <div class="section-title">飞行区域告警</div>
              <div class="section-content">
                <el-form :model="alertConfig" label-width="160px" label-position="right">
                  <el-form-item label="超区域检测">
                    <el-switch v-model="alertConfig.outOfArea" />
                    <span style="margin-left: 8px; color: #94a3b8; font-size: 12px;">检测无人机是否超出规划区域</span>
                  </el-form-item>
                  <el-form-item label="超高度检测">
                    <el-switch v-model="alertConfig.overHeight" />
                    <span style="margin-left: 8px; color: #94a3b8; font-size: 12px;">检测飞行高度是否超标</span>
                  </el-form-item>
                  <el-form-item label="偏离路线阈值">
                    <el-input-number v-model="alertConfig.routeDeviation" :min="10" :max="200" />
                    <span style="margin-left: 8px">米</span>
                    <span style="margin-left: 8px; color: #94a3b8; font-size: 12px;">偏离计划路线超过此距离触发告警</span>
                  </el-form-item>
                </el-form>
              </div>
            </div>

            <div class="config-section">
              <div class="section-title">告警通知设置</div>
              <div class="section-content">
                <el-form :model="alertConfig" label-width="160px" label-position="right">
                  <el-form-item label="站内信通知">
                    <el-switch v-model="alertConfig.notifyInApp" />
                  </el-form-item>
                  <el-form-item label="短信通知">
                    <el-switch v-model="alertConfig.notifySms" />
                  </el-form-item>
                  <el-form-item label="邮件通知">
                    <el-switch v-model="alertConfig.notifyEmail" />
                  </el-form-item>
                  <el-form-item label="告警声音">
                    <el-switch v-model="alertConfig.alertSound" />
                    <span style="margin-left: 8px; color: #94a3b8; font-size: 12px;">实时监控页面播放告警音效</span>
                  </el-form-item>
                </el-form>
              </div>
            </div>
          </div>

          <!-- 备份与维护配置 -->
          <div v-if="activeGroup === 'backup'" class="config-form">
            <div class="config-section">
              <div class="section-title">自动备份</div>
              <div class="section-content">
                <el-form :model="backupConfig" label-width="140px" label-position="right">
                  <el-form-item label="自动备份">
                    <el-switch v-model="backupConfig.autoBackup" />
                  </el-form-item>
                  <el-form-item label="备份周期" v-if="backupConfig.autoBackup">
                    <el-radio-group v-model="backupConfig.backupCycle">
                      <el-radio label="daily">每天</el-radio>
                      <el-radio label="weekly">每周</el-radio>
                      <el-radio label="monthly">每月</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="备份时间" v-if="backupConfig.autoBackup && backupConfig.backupCycle !== 'monthly'">
                    <el-time-picker v-model="backupConfig.backupTime" format="HH:mm" />
                    <span style="margin-left: 8px; color: #94a3b8; font-size: 12px;">建议设置在业务低峰期</span>
                  </el-form-item>
                  <el-form-item label="备份日期" v-if="backupConfig.autoBackup && backupConfig.backupCycle === 'weekly'">
                    <el-select v-model="backupConfig.backupDay" style="width: 120px">
                      <el-option label="周一" :value="1" />
                      <el-option label="周二" :value="2" />
                      <el-option label="周三" :value="3" />
                      <el-option label="周四" :value="4" />
                      <el-option label="周五" :value="5" />
                      <el-option label="周六" :value="6" />
                      <el-option label="周日" :value="7" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="备份类型" v-if="backupConfig.autoBackup">
                    <el-radio-group v-model="backupConfig.backupType">
                      <el-radio label="full">全量备份</el-radio>
                      <el-radio label="incremental">增量备份</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="备份保留天数">
                    <el-input-number v-model="backupConfig.retentionDays" :min="7" :max="90" />
                    <span style="margin-left: 8px">天</span>
                  </el-form-item>
                  <el-form-item label="备份存储路径">
                    <el-input v-model="backupConfig.backupPath" placeholder="/data/backup/" style="width: 280px" />
                  </el-form-item>
                </el-form>
              </div>
            </div>

            <div class="config-section">
              <div class="section-title">手动操作</div>
              <div class="section-content">
                <div class="action-buttons">
                  <el-button type="primary" :loading="backingUp" @click="manualBackup">
                    <el-icon><Download /></el-icon>
                    立即备份
                  </el-button>
                  <el-button type="warning" :loading="restoring" @click="manualRestore">
                    <el-icon><Refresh /></el-icon>
                    数据恢复
                  </el-button>
                  <el-button type="danger" plain :loading="clearing" @click="clearCache">
                    <el-icon><Delete /></el-icon>
                    清理缓存
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Setting, Bell, Download, Refresh, Delete } from '@element-plus/icons-vue'
import { getSystemConfig, saveSystemConfig, backupData, restoreData, clearSystemCache } from '@/api/admin'

const emit = defineEmits(['config-updated'])

const saving = ref(false)
const backingUp = ref(false)
const restoring = ref(false)
const clearing = ref(false)

const activeGroup = ref('system')

const configGroups = [
  { key: 'system', name: '系统参数', desc: '基础设置、数据与接口配置', icon: 'Setting', iconClass: 'icon-system' },
  { key: 'alert', name: '告警阈值', desc: '电量、信号、区域告警规则设置', icon: 'Bell', iconClass: 'icon-alert' },
  { key: 'backup', name: '备份与维护', desc: '自动备份、数据恢复、系统维护', icon: 'Download', iconClass: 'icon-backup' }
]

const currentGroup = computed(() => configGroups.find(g => g.key === activeGroup.value))

// 系统配置
const systemConfig = reactive({
  systemName: '',
  dateFormat: 'YYYY-MM-DD',
  timeFormat: '24h',
  dataRetention: 180,
  apiTimeout: 10,
  exportLimit: 5000
})

// 告警配置
const alertConfig = reactive({
  lowBattery: 20,
  criticalBattery: 10,
  signalWeak: -70,
  signalLossSeconds: 30,
  outOfArea: true,
  overHeight: true,
  routeDeviation: 50,
  notifyInApp: true,
  notifySms: false,
  notifyEmail: true,
  alertSound: true
})

// 备份配置
const backupConfig = reactive({
  autoBackup: true,
  backupCycle: 'daily',
  backupType: 'full',
  backupTime: new Date(2024, 0, 1, 2, 0),
  backupDay: 1,
  retentionDays: 30,
  backupPath: '/data/backup/'
})

// 加载配置
const loadConfig = async () => {
  try {
    const data = await getSystemConfig()
    if (data) {
      if (data.system) {
        Object.assign(systemConfig, data.system)
      }
      if (data.alert) {
        Object.assign(alertConfig, data.alert)
      }
      if (data.backup) {
        const bk = { ...data.backup }
        if (bk.backupTime) {
          const parts = bk.backupTime.split(':')
          bk.backupTime = new Date()
          bk.backupTime.setHours(parseInt(parts[0]), parseInt(parts[1]), 0, 0)
        }
        Object.assign(backupConfig, bk)
      }
    }
  } catch (e) {
    console.error('加载系统配置失败:', e)
  }
}

// 保存配置
const saveConfig = async () => {
  saving.value = true
  try {
    const bundle = {
      system: { ...systemConfig },
      alert: { ...alertConfig },
      backup: {
        ...backupConfig,
        backupTime: backupConfig.backupTime
          ? `${String(backupConfig.backupTime.getHours()).padStart(2, '0')}:${String(backupConfig.backupTime.getMinutes()).padStart(2, '0')}`
          : '02:00'
      }
    }
    await saveSystemConfig(bundle)
    ElMessage.success('配置已保存')
    emit('config-updated')
  } catch (e) {
    ElMessage.error(e.message || '保存配置失败')
  } finally {
    saving.value = false
  }
}

// 手动备份
const manualBackup = async () => {
  backingUp.value = true
  try {
    const record = await backupData()
    ElMessage.success(`数据备份完成 (ID: ${record?.backupId || ''})`)
  } catch (e) {
    ElMessage.error(e.message || '备份失败')
  } finally {
    backingUp.value = false
  }
}

// 手动恢复
const manualRestore = () => {
  ElMessageBox.prompt('请输入要恢复的备份ID', '数据恢复', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入备份ID',
    inputValidator: (val) => val ? true : '请输入备份ID',
    type: 'warning'
  }).then(async ({ value }) => {
    restoring.value = true
    try {
      const record = await restoreData(parseInt(value))
      ElMessage.success(`数据恢复完成 (备份ID: ${record?.backupId || value})`)
    } catch (e) {
      ElMessage.error(e.message || '恢复失败')
    } finally {
      restoring.value = false
    }
  })
}

// 清理缓存
const clearCache = async () => {
  ElMessageBox.confirm('清理缓存可能影响系统性能，确认继续？', '确认清理', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    clearing.value = true
    try {
      await clearSystemCache()
      ElMessage.success('缓存清理完成')
    } catch (e) {
      ElMessage.error(e.message || '清理失败')
    } finally {
      clearing.value = false
    }
  })
}

onMounted(() => {
  loadConfig()
})
</script>

<style scoped>
.system-config {
  padding: 0;
}

.config-nav-card, .config-content-card {
  border-radius: 20px;
  border: 1px solid #e2e8f0;
  background: white;
  overflow: hidden;
}

.config-nav-card :deep(.el-card__body) {
  padding: 8px;
}

.config-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.config-nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.config-nav-item:hover {
  background: #f8fafc;
  transform: translateX(4px);
}

.config-nav-item.active {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
}

.nav-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  transition: all 0.3s ease;
}

.icon-system {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.icon-alert {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.icon-backup {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.config-nav-item.active .nav-icon {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.nav-info {
  flex: 1;
}

.nav-name {
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 2px;
}

.nav-desc {
  font-size: 11px;
  color: #94a3b8;
}

/* 右侧卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.header-icon.icon-system {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.header-icon.icon-alert {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.header-icon.icon-backup {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.header-subtitle {
  font-size: 11px;
  color: #94a3b8;
  letter-spacing: 1px;
}

.header-title {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
}

/* 配置分区 */
.config-section {
  margin-bottom: 28px;
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 20px;
}

.config-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 16px;
  padding-left: 12px;
  border-left: 3px solid #3b82f6;
}

.section-content {
  padding: 0 8px;
}

.config-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.config-form :deep(.el-form-item__label) {
  color: #475569;
  font-weight: 500;
}

.config-form :deep(.el-slider) {
  width: 200px;
}

/* 操作按钮组 */
.action-buttons {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.action-buttons .el-button {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 响应式 */
@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .action-buttons {
    flex-direction: column;
  }
}
</style>
