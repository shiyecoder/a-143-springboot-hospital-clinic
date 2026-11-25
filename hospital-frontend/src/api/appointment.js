import request from '@/utils/request'

export function getAppointmentList(params) {
  return request({
    url: '/api/appointment/list',
    method: 'get',
    params
  })
}

export function addAppointment(data) {
  return request({
    url: '/api/appointment/add',
    method: 'post',
    data
  })
}

export function updateAppointment(data) {
  return request({
    url: '/api/appointment/update',
    method: 'put',
    data
  })
}

export function deleteAppointment(id) {
  return request({
    url: `/api/appointment/${id}`,
    method: 'delete'
  })
}

export function updateAppointmentStatus(data) {
  return request({
    url: '/api/appointment/status',
    method: 'put',
    data
  })
}

export function cancelAppointment(id) {
  return request({
    url: `/api/appointment/cancel/${id}`,
    method: 'put'
  })
}
