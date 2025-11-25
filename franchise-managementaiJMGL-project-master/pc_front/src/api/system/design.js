import request from '@/utils/request'

// 查询设计管理列表
export function listDesign(query) {
  return request({
    url: '/system/design/list',
    method: 'get',
    params: query
  })
}
export function readMeaasge(id) {
  return request({
    url: '/system/design/readMessage/' + id,
    method: 'get'
  })
}

// 查询设计管理详细
export function getDesign(id) {
  return request({
    url: '/system/design/' + id,
    method: 'get'
  })
}

// 新增设计管理
export function addDesign(data) {
  return request({
    url: '/system/design',
    method: 'post',
    data: data
  })
}

// 修改设计管理
export function updateDesign(data) {
  return request({
    url: '/system/design',
    method: 'put',
    data: data
  })
}

// 删除设计管理
export function delDesign(id) {
  return request({
    url: '/system/design/' + id,
    method: 'delete'
  })
}
