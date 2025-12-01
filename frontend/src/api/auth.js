import request from '@/utils/request'

// 用户登录
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 修改密码
export function changePassword(data) {
  return request({
    url: '/auth/change-password',
    method: 'post',
    data
  })
}

// 重置密码（管理员）
export function resetPassword(userId) {
  return request({
    url: `/auth/reset-password/${userId}`,
    method: 'post'
  })
}

