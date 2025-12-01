import request from '@/utils/request'

// 创建用户
export function createUser(data, roleCode) {
  return request({
    url: '/users',
    method: 'post',
    data,
    params: { roleCode }
  })
}

// 更新用户
export function updateUser(id, data) {
  return request({
    url: `/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}

// 封禁/解封用户
export function banUser(id, status) {
  return request({
    url: `/users/${id}/ban`,
    method: 'put',
    params: { status }
  })
}

// 获取用户列表
export function getUserList(params) {
  return request({
    url: '/users',
    method: 'get',
    params
  })
}

// 获取用户详情
export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

// 获取当前用户信息
export function getUserProfile() {
  return request({
    url: '/users/profile',
    method: 'get'
  })
}

// 更新当前用户信息
export function updateUserProfile(data) {
  return request({
    url: '/users/profile',
    method: 'put',
    data
  })
}

// 修改当前用户密码
export function changeUserPassword(data) {
  return request({
    url: '/users/change-password',
    method: 'put',
    data
  })
}
