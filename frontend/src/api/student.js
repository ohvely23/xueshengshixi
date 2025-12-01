import request from '@/utils/request'

// 创建学生
export function createStudent(data) {
  return request({
    url: '/students',
    method: 'post',
    data
  })
}

// 更新学生
export function updateStudent(id, data) {
  return request({
    url: `/students/${id}`,
    method: 'put',
    data
  })
}

// 获取当前学生信息
export function getCurrentStudent() {
  return request({
    url: '/students/current',
    method: 'get'
  })
}

// 根据导师ID获取学生列表
export function getStudentsByTeacher(teacherId) {
  return request({
    url: `/students/teacher/${teacherId}`,
    method: 'get'
  })
}

// 分配导师
export function assignTeacher(studentId, teacherId) {
  return request({
    url: `/students/${studentId}/assign-teacher`,
    method: 'put',
    params: { teacherId }
  })
}

// 分页查询学生
export function getStudentList(params) {
  return request({
    url: '/students',
    method: 'get',
    params
  })
}

// 获取学生详情
export function getStudentById(id) {
  return request({
    url: `/students/${id}`,
    method: 'get'
  })
}
