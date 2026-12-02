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

// 查询参考数据项列表
export function listData(query) {
  return request({
    url: '/model/dict/data/list',
    method: 'get',
    params: query
  })
}

// 查询指定参考数据类型下的有效参考数据项，返回结构与 listData 一致。
export function listValidData(query) {
  return request({ url: '/model/dict/data/valid-list', method: 'get', params: query })
}

// 查询参考数据引用情况：模型基础信息及 fields 引用字段列表
export function listReferenceUsage(query) {
  // 每个模型返回一次，fields 仅包含引用当前 typeId 的字段。
  return request({ url: '/model/dict/data/reference-usage', method: 'get', params: query })
}

// 查询参考数据项详细
export function getData(id) {
  return request({
    url: '/model/dict/data/' + id,
    method: 'get'
  })
}

// 新增参考数据项
export function addData(data) {
  return request({
    url: '/model/dict/data',
    method: 'post',
    data: data
  })
}

// 修改参考数据项
export function updateData(data) {
  return request({
    url: '/model/dict/data',
    method: 'put',
    data: data
  })
}

// 修改参考数据项状态
export function updateDataStatus(id, status) {
  return request({
    url: `/model/dict/data/updateStatus/${id}/${status}`,
    method: 'post'
  })
}

// 删除参考数据项
export function delData(id) {
  return request({
    url: '/model/dict/data/' + id,
    method: 'delete'
  })
}
