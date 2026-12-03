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

// 查询参考数据列表
export function listType(query) {
  return request({
    url: '/model/dict/type/list',
    method: 'get',
    params: query
  })
}

// 查询有效参考数据类型，返回结构与 listType 一致。
export function listValidType(query) {
  return request({ url: '/model/dict/type/valid-list', method: 'get', params: query })
}

// 查询参考数据详细
export function getType(id) {
  return request({
    url: '/model/dict/type/' + id,
    method: 'get'
  })
}

// 新增参考数据
export function addType(data) {
  return request({
    url: '/model/dict/type/',
    method: 'post',
    data: data
  })
}

// 修改参考数据
export function updateType(data) {
  return request({
    url: '/model/dict/type/',
    method: 'put',
    data: data
  })
}

// 修改参考数据状态
export function updateTypeStatus(id, status) {
  return request({
    url: `/model/dict/type/updateStatus/${id}/${status}`,
    method: 'get'
  })
}

// 批量启用或停用参考数据
export function updateTypeStatusBatch(ids, status) {
  return request({
    url: '/model/dict/type/batchStatus/' + status,
    method: 'put',
    data: ids
  })
}

// 删除参考数据
export function delType(id) {
  return request({
    url: '/model/dict/type/' + id,
    method: 'delete'
  })
}
