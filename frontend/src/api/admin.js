import request from '@/utils/request'

export function importNoFlyZones(data) {
  return request('/admin/no-fly-zone/import', {
    method: 'POST',
    data
  })
}
