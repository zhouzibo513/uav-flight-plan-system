import request from '@/utils/request'

export function register(data) {
  return request('/auth/register', {
    method: 'POST',
    data
  })
}

export function login(data) {
  return request('/auth/login', {
    method: 'POST',
    data
  })
}

export function changePassword(data) {
  return request('/auth/change-password', {
    method: 'POST',
    data
  })
}

export function logout() {
  return request('/auth/logout', {
    method: 'POST'
  })
}
