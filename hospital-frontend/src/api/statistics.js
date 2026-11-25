import request from '@/utils/request'

export function getDashboardData() {
  return request({
    url: '/api/statistics/dashboard',
    method: 'get'
  })
}
