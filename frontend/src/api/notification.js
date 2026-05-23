import request from '@/utils/request'

export function getMyNotifications(params) {
  return request('/notifications/my', {
    method: 'GET',
    params
  })
}

export function getUnreadCount() {
  return request('/notifications/my/unread-count', {
    method: 'GET'
  })
}

export function markNotificationRead(notifId) {
  return request(`/notifications/${notifId}/read`, {
    method: 'PUT'
  })
}
