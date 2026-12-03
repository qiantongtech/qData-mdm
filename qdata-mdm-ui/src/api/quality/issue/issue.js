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

// 查询问题数据列表
export function listQualityIssue(query) {
  return request({
    url: '/quality/qualityIssue/list',
    method: 'get',
    params: query
  })
}

// 查询问题数据状态数量
export function getQualityIssueStatusCount(query) {
  return request({
    url: '/quality/qualityIssue/statusCount',
    method: 'get',
    params: query
  })
}

// 查询问题数据详细
export function getQualityIssue(id) {
  return request({
    url: '/quality/qualityIssue/' + id,
    method: 'get'
  })
}

// 新增问题数据
export function addQualityIssue(data) {
  return request({
    url: '/quality/qualityIssue',
    method: 'post',
    data: data
  })
}

// 修改问题数据
export function updateQualityIssue(data) {
  return request({
    url: '/quality/qualityIssue',
    method: 'put',
    data: data
  })
}

// 删除问题数据
export function delQualityIssue(id) {
  return request({
    url: '/quality/qualityIssue/' + id,
    method: 'delete'
  })
}
