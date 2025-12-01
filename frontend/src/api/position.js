import request from '@/utils/request'

// 发布岗位
export function createPosition(data) {
  return request({
    url: '/positions',
    method: 'post',
    data
  })
}

// 更新岗位
export function updatePosition(id, data) {
  return request({
    url: `/positions/${id}`,
    method: 'put',
    data
  })
}

// 更新岗位状态
export function updatePositionStatus(id, status) {
  return request({
    url: `/positions/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// 删除岗位
export function deletePosition(id) {
  return request({
    url: `/positions/${id}`,
    method: 'delete'
  })
}

// 获取岗位列表
export function getPositionList(params) {
  return request({
    url: '/positions',
    method: 'get',
    params
  })
}

// 获取岗位详情
export function getPositionById(id) {
  return request({
    url: `/positions/${id}`,
    method: 'get'
  })
}

