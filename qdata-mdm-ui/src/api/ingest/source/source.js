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

import request from '@/utils/request.js'

// 查询数据库连接下拉列表
export function listIngestDatasourceOptions(query) {
  return request({
    url: '/ingest/dataSource/options',
    method: 'get',
    params: query
  })
}

// 查询来源系统列表
export function listIngestSource(query) {
  return request({
    url: '/ingest/source/list',
    method: 'get',
    params: query
  })
}

// 查询来源系统详细
export function getIngestSource(id) {
  return request({
    url: '/ingest/source/' + id,
    method: 'get'
  })
}

// 新增来源系统
export function addIngestSource(data) {
  return request({
    url: '/ingest/source',
    method: 'post',
    data: data
  })
}

// 修改来源系统
export function updateIngestSource(data) {
  return request({
    url: '/ingest/source',
    method: 'put',
    data: data
  })
}

// 删除来源系统
export function delIngestSource(id) {
  return request({
    url: '/ingest/source/' + id,
    method: 'delete'
  })
}
