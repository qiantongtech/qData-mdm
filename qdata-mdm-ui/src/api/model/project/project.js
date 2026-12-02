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

// 查询主数据域列表
export function listProject(query) {
  return request({
    url: '/model/project/list',
    method: 'get',
    params: query
  })
}

// 查询主数据域列表 不分页
export function treeProject() {
  return request({
    url: '/model/project/tree',
    method: 'get'
  })
}

// 查询主数据域详细
export function getProject(id) {
  return request({
    url: '/model/project/' + id,
    method: 'get'
  })
}

// 新增主数据域
export function addProject(data) {
  return request({
    url: '/model/project',
    method: 'post',
    data: data
  })
}

// 修改主数据域
export function updateProject(data) {
  return request({
    url: '/model/project',
    method: 'put',
    data: data
  })
}

// 修改主数据域状态
export function updateProjectStatus(id, status) {
  return request({
    url: `/model/project/updateStatus/${id}/${status}`,
    method: 'get'
  })
}

// 删除主数据域
export function delProject(id) {
  return request({
    url: '/model/project/' + id,
    method: 'delete'
  })
}
