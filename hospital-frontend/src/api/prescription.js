import request from '@/utils/request'

export function getPrescriptionList(params) {
  return request({
    url: '/api/prescription/list',
    method: 'get',
    params
  })
}

export function getPrescriptionById(id) {
  return request({
    url: `/api/prescription/${id}`,
    method: 'get'
  })
}

export function addPrescription(data) {
  return request({
    url: '/api/prescription/add',
    method: 'post',
    data
  })
}

export function updatePrescription(data) {
  return request({
    url: '/api/prescription/update',
    method: 'put',
    data
  })
}

export function deletePrescription(id) {
  return request({
    url: `/api/prescription/${id}`,
    method: 'delete'
  })
}

export function updatePrescriptionStatus(data) {
  return request({
    url: '/api/prescription/status',
    method: 'put',
    data
  })
}
