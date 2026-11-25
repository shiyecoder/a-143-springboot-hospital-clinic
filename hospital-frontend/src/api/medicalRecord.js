import request from '@/utils/request'

export function getMedicalRecordList(params) {
  return request({
    url: '/api/medicalRecord/list',
    method: 'get',
    params
  })
}

export function addMedicalRecord(data) {
  return request({
    url: '/api/medicalRecord/add',
    method: 'post',
    data
  })
}

export function updateMedicalRecord(data) {
  return request({
    url: '/api/medicalRecord/update',
    method: 'put',
    data
  })
}

export function deleteMedicalRecord(id) {
  return request({
    url: `/api/medicalRecord/${id}`,
    method: 'delete'
  })
}
