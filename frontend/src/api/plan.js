import request from '@/utils/request'

// 创建实习计划
export function createPlan(data) {
  return request({
    url: '/internship-plans',
    method: 'post',
    data
  })
}

// 更新实习计划
export function updatePlan(id, data) {
  return request({
    url: `/internship-plans/${id}`,
    method: 'put',
    data
  })
}

// 删除实习计划
export function deletePlan(id) {
  return request({
    url: `/internship-plans/${id}`,
    method: 'delete'
  })
}

// 获取实习计划列表（按导师）
export function getPlanList(params) {
  return request({
    url: `/internship-plans/teacher/${params.teacherId}`,
    method: 'get',
    params
  })
}

// 获取实习计划详情
export function getPlanById(id) {
  return request({
    url: `/internship-plans/${id}`,
    method: 'get'
  })
}

// 更新计划进度
export function updatePlanProgress(id, progress) {
  return request({
    url: `/internship-plans/${id}/progress`,
    method: 'put',
    data: { progress }
  })
}

