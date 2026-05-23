import request from '@/utils/request'

export function getOperatorDashboard() {
  return request('/operator/dashboard/stats', {
    method: 'GET'
  })
}

export function createOperatorPlan(data) {
  return request('/operator/plan/create', {
    method: 'POST',
    data
  })
}

export function getMyPlans(params) {
  return request('/operator/plan/my/page', {
    method: 'GET',
    params
  })
}

export function getDraftPlans(params) {
  return request('/operator/plan/draft/page', {
    method: 'GET',
    params
  })
}

export function getPlanDetail(planId) {
  return request(`/operator/plan/${planId}`, {
    method: 'GET'
  })
}

export function deletePlan(planId) {
  return request(`/operator/plan/${planId}`, {
    method: 'DELETE'
  })
}

export function revertPlanToDraft(planId) {
  return request(`/operator/plan/${planId}/revert`, {
    method: 'POST'
  })
}

export function validateAirspace(data) {
  return request('/operator/no-fly-zone/validate', {
    method: 'POST',
    data
  })
}

export function createUav(data) {
  return request('/operator/uav/create', {
    method: 'POST',
    data
  })
}

export function getMyUavs() {
  return request('/operator/uav/my', {
    method: 'GET'
  })
}

export function unbindUav(uavId) {
  return request('/operator/uav/unbind', {
    method: 'POST',
    params: { uavId }
  })
}
