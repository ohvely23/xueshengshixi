import request from '@/utils/request'

// 创建评价
export function createEvaluation(data) {
  return request({
    url: '/evaluations',
    method: 'post',
    data
  })
}

// 更新评价
export function updateEvaluation(id, data) {
  return request({
    url: `/evaluations/${id}`,
    method: 'put',
    data
  })
}

// 删除评价
export function deleteEvaluation(id) {
  return request({
    url: `/evaluations/${id}`,
    method: 'delete'
  })
}

// 获取评价列表
export function getEvaluationList(params) {
  return request({
    url: '/evaluations',
    method: 'get',
    params
  })
}

// 获取对某人的评价
export function getEvaluationsByEvaluated(evaluatedId, evaluationType) {
  return request({
    url: `/evaluations/evaluated/${evaluatedId}`,
    method: 'get',
    params: { evaluationType }
  })
}

// 获取某人做出的评价
export function getEvaluationsByEvaluator(evaluatorId, evaluationType) {
  return request({
    url: `/evaluations/evaluator/${evaluatorId}`,
    method: 'get',
    params: { evaluationType }
  })
}

// 获取企业的评价
export function getCompanyEvaluations(companyId) {
  return request({
    url: `/evaluations/company/${companyId}`,
    method: 'get'
  })
}
