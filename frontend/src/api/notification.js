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

// 管理员：向指定用户发送通知
export function sendToUser(data) {
  return request('/notifications/sendToUser', {
    method: 'POST',
    data
  })
}

// 管理员：向全体用户发送广播通知
export function broadcastNotification(data) {
  return request('/notifications/broadcast', {
    method: 'POST',
    data
  })
}

// 管理员：获取所有活跃用户列表（选择接收人用）
export function getAllUsersSimple() {
  return request('/notifications/users', {
    method: 'GET'
  })
}
