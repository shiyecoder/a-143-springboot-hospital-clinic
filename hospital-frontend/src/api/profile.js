import request from '@/utils/request'

export function getProfile() {
  return request({
    url: '/api/profile/info',
    method: 'get'
  })
}

export function updateProfile(data) {
  return request({
    url: '/api/profile/update',
    method: 'put',
    data
  })
}

export function changePassword(data) {
  return request({
    url: '/api/profile/password',
    method: 'put',
    data
  })
}

export function uploadAvatar(formData) {
  return request({
    url: '/api/profile/avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
