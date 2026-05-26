import request from '@/utils/request'

// 飞行管理 - 获取已通过审批的计划（待起飞）
export function getApprovedPlans() {
  return request('/monitor/approved-plans')
}

// 飞行管理 - 获取飞行中的计划
export function getActiveFlights() {
  return request('/monitor/active-flights')
}

// 飞行管理 - 获取已完成的计划
export function getCompletedPlans() {
  return request('/monitor/completed-plans')
}

// 飞行管理 - 起飞
export function takeoff(planId) {
  return request(`/monitor/${planId}/takeoff`, { method: 'POST' })
}

// 飞行管理 - 降落
export function land(planId) {
  return request(`/monitor/${planId}/land`, { method: 'POST' })
}

// 实时监控 - 获取所有活跃飞行状态
export function getAllRealtimeStatus() {
  return request('/monitor/realtime/all')
}

// 实时监控 - 获取单个计划实时状态
export function getRealtimeStatus(planId) {
  return request(`/monitor/${planId}/realtime`)
}

// 轨迹回放 - 获取轨迹点列表
export function getTrajectory(planId) {
  return request(`/monitor/${planId}/trajectory`)
}

// SSE 端点地址（不经过 request 封装，直接给 EventSource 用）
export function getSseUrl() {
  const token = localStorage.getItem('uav_token')
  return `/api/monitor/sse${token ? '?token=' + encodeURIComponent(token) : ''}`
}

// 告警 - 分页查询
export function getAlerts(params) {
  return request('/monitor/alerts', { params })
}

// 告警 - 统计
export function getAlertStats() {
  return request('/monitor/alerts/stats')
}

// 告警 - 详情
export function getAlertDetail(alertId) {
  return request(`/monitor/alerts/${alertId}`)
}

// 告警 - 确认
export function confirmAlert(alertId, data) {
  return request(`/monitor/alerts/${alertId}/confirm`, { method: 'POST', data })
}

// 告警 - 解决
export function resolveAlert(alertId, data) {
  return request(`/monitor/alerts/${alertId}/resolve`, { method: 'POST', data })
}

// 无人机总数
export function getUavCount() {
  return request('/monitor/uavs/count')
}

// 飞行计划总数
export function getPlanCount() {
  return request('/monitor/plans/count')
}
