import request from '@/utils/request'

export function getUserById(userId) {
  return request(`/users/${userId}`, {
    method: 'GET'
  })
}

export function updateMyProfile(data) {
  return request('/users/me/profile', {
    method: 'PUT',
    data
  })
}
