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

// 查询主数据质量任务执行实例列表
export function executeQualitytask(taskId) {
  return request({ url: '/quality/qualitytaskinstance/execute/' + taskId, method: 'post' })
}

export function listQualitytaskinstance(query) {
  return request({
    url: '/quality/qualitytaskinstance/list',
    method: 'get',
    params: query
  })
}

// 查询主数据质量任务执行实例详细
export function getQualitytaskinstance(id) {
  return request({
    url: '/quality/qualitytaskinstance/' + id,
    method: 'get'
  })
}

// 新增主数据质量任务执行实例
export function addQualitytaskinstance(data) {
  return request({
    url: '/quality/qualitytaskinstance',
    method: 'post',
    data: data
  })
}

// 修改主数据质量任务执行实例
export function updateQualitytaskinstance(data) {
  return request({
    url: '/quality/qualitytaskinstance',
    method: 'put',
    data: data
  })
}

// 删除主数据质量任务执行实例
export function delQualitytaskinstance(id) {
  return request({
    url: '/quality/qualitytaskinstance/' + id,
    method: 'delete'
  })
}
