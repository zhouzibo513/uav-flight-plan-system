const roleAliases = {
  operator: 'operator',
  role_operator: 'operator',
  approver: 'approver',
  role_approver: 'approver',
  monitor: 'monitor',
  role_monitor: 'monitor',
  admin: 'admin',
  role_admin: 'admin',
  '操作人员': 'operator',
  '审批人员': 'approver',
  '监控人员': 'monitor',
  '管理员': 'admin',
  '系统管理员': 'admin'
}

export function normalizeRole(role) {
  const normalized = String(role || '').trim().toLowerCase()
  return roleAliases[normalized] || ''
}

export function getRoleHomePath(role) {
  const normalizedRole = normalizeRole(role)
  return normalizedRole ? `/${normalizedRole}/home` : '/login'
}

export function clearAuthState() {
  localStorage.removeItem('uav_token')
  localStorage.removeItem('uav_role')
  localStorage.removeItem('uav_user')
  sessionStorage.removeItem('uav_session_login')
}

export function getStoredAuth() {
  return {
    token: localStorage.getItem('uav_token'),
    role: normalizeRole(localStorage.getItem('uav_role'))
  }
}
