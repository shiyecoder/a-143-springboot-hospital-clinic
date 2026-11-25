import request from '@/utils/request'

export function getChargeList(params) {
  return request({
    url: '/api/charge/list',
    method: 'get',
    params
  })
}

export function addCharge(data) {
  return request({
    url: '/api/charge/add',
    method: 'post',
    data
  })
}

export function updateCharge(data) {
  return request({
    url: '/api/charge/update',
    method: 'put',
    data
  })
}

export function deleteCharge(id) {
  return request({
    url: `/api/charge/${id}`,
    method: 'delete'
  })
}

export function payCharge(data) {
  return request({
    url: '/api/charge/pay',
    method: 'put',
    data
  })
}

export function refundCharge(id) {
  return request({
    url: `/api/charge/refund/${id}`,
    method: 'put'
  })
}
