import request from '@/utils/request'

export function getDoctorList(params) {
  return request({
    url: '/api/doctor/list',
    method: 'get',
    params
  })
}

export function getAllDoctors() {
  return request({
    url: '/api/doctor/all',
    method: 'get'
  })
}

export function getDoctorById(id) {
  return request({
    url: `/api/doctor/${id}`,
    method: 'get'
  })
}

export function getDoctorsByDept(deptId) {
  return request({
    url: `/api/doctor/byDept/${deptId}`,
    method: 'get'
  })
}

export function addDoctor(data) {
  return request({
    url: '/api/doctor/add',
    method: 'post',
    data
  })
}

export function updateDoctor(data) {
  return request({
    url: '/api/doctor/update',
    method: 'put',
    data
  })
}

export function deleteDoctor(id) {
  return request({
    url: `/api/doctor/${id}`,
    method: 'delete'
  })
}
