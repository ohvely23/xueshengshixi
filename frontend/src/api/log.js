import request from '@/utils/request'

// 分页查询操作日志
export function getOperationLogList(params) {
  return request({
    url: '/operation-logs',
    method: 'get',
    params
  })
}

