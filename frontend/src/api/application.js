import request from '@/utils/request'

// 提交求职申请
export function submitApplication(data) {
  return request({
    url: '/applications',
    method: 'post',
    data
  })
}

// 更新申请状态
export function updateApplicationStatus(id, status, feedback) {
  return request({
    url: `/applications/${id}/status`,
    method: 'put',
    params: { status, feedback }
  })
}

// 获取学生的申请列表
export function getApplicationsByStudent(params) {
  return request({
    url: '/applications/student',
    method: 'get',
    params
  })
}

// 获取企业收到的申请列表
export function getApplicationsByCompany(params) {
  return request({
    url: '/applications/company',
    method: 'get',
    params
  })
}

// 获取申请详情
export function getApplicationById(id) {
  return request({
    url: `/applications/${id}`,
    method: 'get'
  })
}

// 获取学生已被录用的企业列表
export function getHiredCompanies() {
  return request({
    url: '/applications/hired-companies',
    method: 'get'
  })
}

// 获取申请详情（包含学生、导师、评价等完整信息）
export function getApplicationDetail(id) {
  return request({
    url: `/applications/${id}/detail`,
    method: 'get'
  })
}

// 获取导师的学生申请列表
export function getApplicationsByTeacher(params) {
  return request({
    url: '/applications/teacher',
    method: 'get',
    params
  })
}
