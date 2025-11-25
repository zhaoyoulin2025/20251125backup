import request from '@/utils/request'

// 查询设计流程详情（文件上传、提交审核、审核结果记录）列表
export function listDetail(id) {
  return request({
    url: '/system/detail/list/'+id,
    method: 'get'
  })
}

// 查询设计流程详情（文件上传、提交审核、审核结果记录）详细
export function getDetail(id) {
  return request({
    url: '/system/detail/' + id,
    method: 'get'
  })
}

// 新增设计流程详情（文件上传、提交审核、审核结果记录）
export function addDetail(data) {
  return request({
    url: '/system/detail',
    method: 'post',
    data: data
  })
}

// 修改设计流程详情（文件上传、提交审核、审核结果记录）
export function updateDetail(data) {
  return request({
    url: '/system/detail',
    method: 'put',
    data: data
  })
}

// 删除设计流程详情（文件上传、提交审核、审核结果记录）
export function delDetail(id) {
  return request({
    url: '/system/detail/' + id,
    method: 'delete'
  })
}
