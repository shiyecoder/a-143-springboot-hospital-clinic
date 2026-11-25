import request from '@/utils/request'

export function getScheduleList(params) {
  return request({
    url: '/api/schedule/list',
    method: 'get',
    params
  })
}

export function addSchedule(data) {
  return request({
    url: '/api/schedule/add',
    method: 'post',
    data
  })
}

export function updateSchedule(data) {
  return request({
    url: '/api/schedule/update',
    method: 'put',
    data
  })
}

export function deleteSchedule(id) {
  return request({
    url: `/api/schedule/${id}`,
    method: 'delete'
  })
}
