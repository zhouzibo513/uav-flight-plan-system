import request from '@/utils/request'

export function getApproverDashboard() {
  return request('/approver/dashboard/stats', {
    method: 'GET'
  })
}

// 分页查询待审批计划
export function getPendingPlans(params) {
  return request('/approver/plan/pending/page', {
    method: 'GET',
    params
  })
}

// 查看飞行计划详情
export function getPlanDetail(planId) {
  return request(`/approver/plan/${planId}`, {
    method: 'GET'
  })
}

// 审批通过
export function approvePlan(planId, data) {
  return request(`/approver/plan/${planId}/approve`, {
    method: 'POST',
    data
  })
}

// 驳回计划
export function rejectPlan(planId, data) {
  return request(`/approver/plan/${planId}/reject`, {
    method: 'POST',
    data
  })
}

// 退回计划
export function returnPlan(planId, data) {
  return request(`/approver/plan/${planId}/return`, {
    method: 'POST',
    data
  })
}

// 分页查询审批记录
export function getAuditRecords(params) {
  return request('/approver/audit/page', {
    method: 'GET',
    params
  })
}

// 分页查询流程跟踪计划列表
export function getTrackingPlans(params) {
  return request('/approver/tracking/page', {
    method: 'GET',
    params
  })
}

// 查询某个计划的审批流程时间线
export function getPlanTimeline(planId) {
  return request(`/approver/plan/${planId}/timeline`, {
    method: 'GET'
  })
}

// 查询审批人个人统计
export function getApproverProfileStats() {
  return request('/approver/profile/stats', {
    method: 'GET'
  })
}
