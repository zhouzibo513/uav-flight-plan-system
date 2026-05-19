<template>
  <div class="dashboard-page">
    <!-- Hero区域 -->
    <el-card class="hero-card" shadow="never">
      <div class="hero-content">
        <div class="hero-copy">
          <div class="title-badge">ADMIN DASHBOARD</div>
          <h1>系统管理控制台</h1>
          <p>
            全面管理系统用户、角色权限、操作日志和系统配置，确保无人机飞行计划管理系统稳定运行。
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" class="btn-users" @click="goToUsers">
              <el-icon class="btn-icon"><UserFilled /></el-icon>
              用户管理
            </el-button>
            <el-button size="large" class="btn-logs" @click="goToLogs">
              <el-icon class="btn-icon"><Document /></el-icon>
              查看日志
            </el-button>
          </div>
        </div>

        <div class="hero-metrics">
          <div class="hero-mini-card" v-for="item in stats" :key="item.title">
            <div class="mini-card-icon" :style="{ background: item.color }">
              <el-icon :size="24"><component :is="item.icon" /></el-icon>
            </div>
            <span class="mini-label">{{ item.title }}</span>
            <strong class="mini-value">{{ item.value }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 内容区域 - 调整布局 -->
    <el-row :gutter="24" class="content-section">
      <!-- 左侧：最近操作记录 -->
      <el-col :xs="24" :lg="16">
        <el-card class="panel-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon operation-icon">
                  <el-icon><Document /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">RECENT OPERATIONS</span>
                  <h3>最近操作记录</h3>
                </div>
              </div>
              <el-button type="primary" link @click="$emit('view-all-logs')">
                查看全部
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          
          <el-table :data="recentOperations" stripe class="modern-table" style="width: 100%">
            <el-table-column prop="user" label="操作人" width="120">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><User /></el-icon>
                  <span>{{ row.user }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="action" label="操作内容" min-width="200">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><Flag /></el-icon>
                  <span>{{ row.action }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="操作时间" width="180">
              <template #default="{ row }">
                <div class="table-cell-with-icon">
                  <el-icon><Clock /></el-icon>
                  <span>{{ row.time }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="ip" label="IP地址" width="140">
              <template #default="{ row }">
                <el-tag size="small" effect="light" round>{{ row.ip }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <!-- 快捷操作 - 移到左侧下方 -->
        <el-card class="panel-card mt-20" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon quick-icon">
                  <el-icon><Setting /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">QUICK ACTIONS</span>
                  <h3>快捷操作</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" plain @click="goToUsers">
              <el-icon><UserFilled /></el-icon>
              用户管理
            </el-button>
            <el-button type="success" plain @click="goToRoles">
              <el-icon><Lock /></el-icon>
              角色权限
            </el-button>
            <el-button type="info" plain @click="goToConfig">
              <el-icon><Setting /></el-icon>
              系统设置
            </el-button>
            <el-button type="warning" plain @click="handleBackup">
              <el-icon><Download /></el-icon>
              数据备份
            </el-button>
            <el-button type="danger" plain @click="handleClearCache">
              <el-icon><Delete /></el-icon>
              清理缓存
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：系统状态 -->
      <el-col :xs="24" :lg="8">
        <el-card class="panel-card" shadow="hover">
          <template #header>
            <div class="card-header-modern">
              <div class="header-left">
                <div class="header-icon status-icon">
                  <el-icon><Monitor /></el-icon>
                </div>
                <div class="header-text">
                  <span class="header-subtitle">SYSTEM STATUS</span>
                  <h3>系统状态</h3>
                </div>
              </div>
            </div>
          </template>
          <div class="status-list">
            <div class="status-item">
              <div class="status-left">
                <el-icon><Monitor /></el-icon>
                <span>服务器状态</span>
              </div>
              <el-tag type="success" size="small" effect="dark" round>{{ systemStatus.serverStatus }}</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><DataAnalysis /></el-icon>
                <span>数据库连接</span>
              </div>
              <el-tag type="success" size="small" effect="dark" round>{{ systemStatus.dbStatus }}</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><Connection /></el-icon>
                <span>Redis缓存</span>
              </div>
              <el-tag type="success" size="small" effect="dark" round>{{ systemStatus.redisStatus }}</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><Coin /></el-icon>
                <span>当前版本</span>
              </div>
              <el-tag type="info" size="small" effect="dark" round>{{ systemStatus.appVersion }}</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><Timer /></el-icon>
                <span>最后备份</span>
              </div>
              <span class="status-value">{{ systemStatus.lastBackup }}</span>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><TrendCharts /></el-icon>
                <span>运行时长</span>
              </div>
              <span class="status-value">{{ systemStatus.uptime }}</span>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><Cpu /></el-icon>
                <span>CPU使用率</span>
              </div>
              <el-tag type="success" size="small" effect="dark" round>23%</el-tag>
            </div>
            <div class="status-item">
              <div class="status-left">
                <el-icon><DataBoard /></el-icon>
                <span>内存使用率</span>
              </div>
              <el-tag type="success" size="small" effect="dark" round>45%</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  UserFilled, Document, ArrowRight, User, Flag, Clock,
  Monitor, DataAnalysis, Connection, Coin, Timer, TrendCharts, 
  Setting, Lock, Download, Delete, Cpu, DataBoard
} from '@element-plus/icons-vue'

const props = defineProps({
  stats: { type: Array, default: () => [] },
  systemStatus: { type: Object, default: () => ({}) },
  recentOperations: { type: Array, default: () => [] }
})

const emit = defineEmits(['view-all-logs'])

const goToUsers = () => {
  window.dispatchEvent(new CustomEvent('admin-menu-change', { detail: { index: 'users' } }))
}

const goToRoles = () => {
  window.dispatchEvent(new CustomEvent('admin-menu-change', { detail: { index: 'roles' } }))
}

const goToLogs = () => {
  emit('view-all-logs')
}

const goToConfig = () => {
  window.dispatchEvent(new CustomEvent('admin-menu-change', { detail: { index: 'config' } }))
}

const handleBackup = () => {
  ElMessage.success('正在执行数据备份...')
}

const handleClearCache = () => {
  ElMessageBox.confirm('清理缓存可能影响系统性能，确认继续？', '确认清理', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('缓存清理完成')
  })
}
</script>

<style scoped>
/* 只保留组件特有的样式，公共样式由 dashboard-components.css 提供 */
.status-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f1f5f9;
}

.status-item:last-child {
  border-bottom: none;
}

.status-left {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #475569;
  font-size: 14px;
}

.status-left .el-icon {
  color: #3b82f6;
  font-size: 16px;
}

.status-value {
  color: #1e293b;
  font-size: 13px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.quick-actions .el-button {
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border-radius: 12px;
  padding: 10px 0;
}

.quick-actions .el-button:hover {
  transform: translateY(-2px);
}

.mt-20 {
  margin-top: 20px;
}

/* 图标渐变颜色 - 覆盖公共样式 */
.operation-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  color: white !important;
}

.status-icon {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%) !important;
  color: white !important;
}

.quick-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%) !important;
  color: white !important;
}
</style>