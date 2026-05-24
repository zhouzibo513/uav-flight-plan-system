import request from '@/utils/request'

// ==================== 仪表盘 ====================
export function getAdminDashboardStats() {
  return request('/admin/dashboard/stats', { method: 'GET' })
}

// ==================== 用户管理 ====================
export function getAdminUserList(params) {
  return request('/admin/users/list', { method: 'GET', params })
}

export function freezeUser(userId) {
  return request(`/admin/users/${userId}/freeze`, { method: 'POST' })
}

// ==================== 系统配置 ====================
export function getSystemConfig() {
  return request('/admin/system-config', { method: 'GET' })
}

export function saveSystemConfig(data) {
  return request('/admin/system-config', { method: 'PUT', data })
}

export function clearSystemCache() {
  return request('/admin/system-config/cache/clear', { method: 'POST' })
}

export function getSystemConfigRows() {
  return request('/admin/system-config/rows', { method: 'GET' })
}

// ==================== 操作日志 ====================
export function getOperationLogList(params) {
  return request('/admin/operation-logs/list', { method: 'GET', params })
}

export function countOperationLogs(params) {
  return request('/admin/operation-logs/count', { method: 'GET', params })
}

// ==================== 数据备份 ====================
export function backupData() {
  return request('/admin/backup/data', { method: 'POST' })
}

export function restoreData(backupId) {
  return request(`/admin/backup/${backupId}/restore`, { method: 'POST' })
}

// ==================== 系统状态 ====================
export function getSystemStatus() {
  return request('/admin/system/status', { method: 'GET' })
}

// ==================== 禁飞区管理 ====================
export function getNoFlyZone(zoneId) {
  return request(`/admin/no-fly-zone/${zoneId}`, { method: 'GET' })
}

export function listNoFlyZones(params) {
  return request('/admin/no-fly-zone/list', { method: 'GET', params })
}

export function createNoFlyZone(data) {
  return request('/admin/no-fly-zone/create', { method: 'POST', data })
}

export function updateNoFlyZone(data) {
  return request('/admin/no-fly-zone/update', { method: 'POST', data })
}

export function deleteNoFlyZone(zoneId) {
  return request(`/admin/no-fly-zone/${zoneId}`, { method: 'DELETE' })
}

export function importNoFlyZones(data) {
  return request('/admin/no-fly-zone/import', { method: 'POST', data })
}
