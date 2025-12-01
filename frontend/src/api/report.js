import request from '@/utils/request'

// 创建周报
export function createReport(data) {
  return request({
    url: '/weekly-reports',
    method: 'post',
    data
  })
}

// 更新周报
export function updateReport(id, data) {
  return request({
    url: `/weekly-reports/${id}`,
    method: 'put',
    data
  })
}

// 删除周报
export function deleteReport(id) {
  return request({
    url: `/weekly-reports/${id}`,
    method: 'delete'
  })
}

// 获取学生的周报列表
export function getReportsByStudent(params) {
  return request({
    url: '/weekly-reports/student',
    method: 'get',
    params
  })
}

// 获取企业的周报列表
export function getReportsByCompany(params) {
  return request({
    url: '/weekly-reports/company',
    method: 'get',
    params
  })
}

// 企业评价周报
export function commentReportByCompany(id, comment) {
  return request({
    url: `/weekly-reports/${id}/company-comment`,
    method: 'post',
    params: { comment }
  })
}

// 企业添加评价（别名）
export function addCompanyComment(id, comment) {
  return commentReportByCompany(id, comment)
}

// 导师评价周报
export function commentReportByTeacher(id, comment) {
  return request({
    url: `/weekly-reports/${id}/teacher-comment`,
    method: 'post',
    params: { comment }
  })
}

// 导师添加评价（别名）
export function addTeacherComment(id, comment) {
  return commentReportByTeacher(id, comment)
}

// 获取周报详情
export function getReportById(id) {
  return request({
    url: `/weekly-reports/${id}`,
    method: 'get'
  })
}

