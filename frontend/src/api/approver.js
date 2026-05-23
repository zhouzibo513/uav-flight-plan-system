import request from '@/utils/request'

export function getApproverDashboard() {
  return request('/approver/dashboard/stats', {
    method: 'GET',
    skipAuthRedirect: true
  })
}
