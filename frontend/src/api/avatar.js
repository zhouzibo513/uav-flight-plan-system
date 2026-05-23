import request from '@/utils/request'

export function getAvatar(userId) {
  return request('/avatar/get', {
    method: 'GET',
    params: { userId }
  })
}

export function uploadAvatar(userId, file) {
  const data = new FormData()
  data.append('userId', userId)
  data.append('file', file)

  return request('/avatar/upload', {
    method: 'POST',
    data
  })
}

export function deleteAvatar(userId) {
  return request('/avatar/delete', {
    method: 'DELETE',
    params: { userId }
  })
}
