import request from '@/utils/request'

// 创建新闻
export function createNews(data) {
  return request({
    url: '/news',
    method: 'post',
    data
  })
}

// 更新新闻
export function updateNews(id, data) {
  return request({
    url: `/news/${id}`,
    method: 'put',
    data
  })
}

// 删除新闻
export function deleteNews(id) {
  return request({
    url: `/news/${id}`,
    method: 'delete'
  })
}

// 获取新闻列表
export function getNewsList(params) {
  return request({
    url: '/news',
    method: 'get',
    params
  })
}

// 获取新闻详情
export function getNewsById(id) {
  return request({
    url: `/news/${id}`,
    method: 'get'
  })
}

