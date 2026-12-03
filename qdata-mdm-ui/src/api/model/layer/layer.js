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

// 查询模型目录层级列表
export function listLayer(query) {
  return request({
    url: '/model/layer/list',
    method: 'get',
    params: query
  })
}

// 查询模型目录层级列表
export function treeLayer(query) {
  return request({
    url: '/model/layer/tree',
    method: 'get',
    params: query
  })
}

// 查询模型目录层级详细
export function getLayer(id) {
  return request({
    url: '/model/layer/' + id,
    method: 'get'
  })
}

// 新增模型目录层级
export function addLayer(data) {
  return request({
    url: '/model/layer/',
    method: 'post',
    data: data
  })
}

// 修改模型目录层级
export function updateLayer(data) {
  return request({
    url: '/model/layer/',
    method: 'put',
    data: data
  })
}

// 修改模型目录层级状态
export function updateLayerStatus(id, status) {
  return request({
    url: `/model/layer/updateStatus/${id}/${status}`,
    method: 'get'
  })
}

// 删除模型目录层级
export function delLayer(id) {
  return request({
    url: '/model/layer/' + id,
    method: 'delete'
  })
}
