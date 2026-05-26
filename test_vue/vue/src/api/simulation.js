import request from '@/utils/request'

/** 创建测试计划（已通过，可直接开始飞行） */
export function createTestPlan(data) {
  return request.post('/simulation/test/plan', data || {})
}

/** 操作员：开始模拟飞行 */
export function startSimulation(planId) {
  return request.post(`/simulation/${planId}/start`)
}

/** 操作员：停止模拟飞行 */
export function stopSimulation(planId) {
  return request.post(`/simulation/${planId}/stop`)
}

/** 监控：实时状态 */
export function getStatus(planId) {
  return request.get(`/simulation/${planId}/status`)
}

/** 监控：轨迹 */
export function getTrajectory(planId) {
  return request.get(`/simulation/${planId}/trajectory`)
}

/** 监控人员专用路径（与上面等价） */
export function getMonitorRealtime(planId) {
  return request.get(`/monitor/${planId}/realtime`)
}

export function getMonitorTrajectory(planId) {
  return request.get(`/monitor/${planId}/trajectory`)
}

export function listActive() {
  return request.get('/simulation/active')
}
