import request from '@/utils/request'

export function getRoleList(params) {
  return request({
    url: '/api/role/list',
    method: 'get',
    params
  })
}

export function getAllRoles() {
  return request({
    url: '/api/role/all',
    method: 'get'
  })
}

export function addRole(data) {
  return request({
    url: '/api/role/add',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/api/role/update',
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/api/role/${id}`,
    method: 'delete'
  })
}

export function assignMenus(data) {
  return request({
    url: '/api/role/assignMenus',
    method: 'post',
    data
  })
}

export function getRoleMenus(roleId) {
  return request({
    url: `/api/role/menus/${roleId}`,
    method: 'get'
  })
}
