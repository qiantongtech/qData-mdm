/*
 * This file is part of qData-mdm.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData-mdm logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

import request from '@/utils/request'

// 查询分发任务列表
export function listTASK(query) {
  return request({
    url: '/dist/task/list',
    method: 'get',
    params: query
  })
}

// 查询分发任务详细
// 向导回显可按需加载筛选条件和分发字段映射；默认详情保持生成器原有响应规模。
export function getTASK(id, options = {}) {
  return request({
    url: '/dist/task/' + id,
    method: 'get',
    params: options
  })
}

// 人工执行分发任务一次
export function runTASK(id) {
  return request({
    url: '/dist/task/' + id + '/run',
    method: 'post'
  })
}

// 与 Pro2 离线任务一致，由服务端完整克隆任务及关联配置。
export function cloneTASK(id) {
  return request({
    url: '/dist/task/' + id + '/clone',
    method: 'post'
  })
}

// 新增分发任务
export function addTASK(data) {
  return request({
    url: '/dist/task',
    method: 'post',
    data: data
  })
}

// 修改分发任务
export function updateTASK(data) {
  return request({
    url: '/dist/task',
    method: 'put',
    data: data
  })
}

// 删除分发任务
export function delTASK(id) {
  return request({
    url: '/dist/task/' + id,
    method: 'delete'
  })
}
