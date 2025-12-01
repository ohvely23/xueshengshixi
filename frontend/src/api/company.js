import request from '@/utils/request'

// 创建企业
export function createCompany(data) {
  return request({
    url: '/companies',
    method: 'post',
    data
  })
}

// 更新企业
export function updateCompany(id, data) {
  return request({
    url: `/companies/${id}`,
    method: 'put',
    data
  })
}

// 获取当前企业信息
export function getCurrentCompany() {
  return request({
    url: '/companies/current',
    method: 'get'
  })
}

// 获取企业详情
export function getCompanyById(id) {
  return request({
    url: `/companies/${id}`,
    method: 'get'
  })
}

// 分页查询企业
export function getCompanyList(params) {
  return request({
    url: '/companies',
    method: 'get',
    params
  })
}

