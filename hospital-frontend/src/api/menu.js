import request from '@/utils/request'

export function getMenuList() {
  return request({
    url: '/api/menu/list',
    method: 'get'
  })
}

export function getMenuTree() {
  return request({
    url: '/api/menu/tree',
    method: 'get'
  })
}

export function getMenuTreeByRole() {
  return request({
    url: '/api/menu/treeByRole',
    method: 'get'
  })
}

export function addMenu(data) {
  return request({
    url: '/api/menu/add',
    method: 'post',
    data
  })
}

export function updateMenu(data) {
  return request({
    url: '/api/menu/update',
    method: 'put',
    data
  })
}

export function deleteMenu(id) {
  return request({
    url: `/api/menu/${id}`,
    method: 'delete'
  })
}
