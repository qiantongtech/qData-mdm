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

// 查询主数据模型基本信息列表
export function listBase(query) {
  return request({
    url: '/model/base/list',
    method: 'get',
    params: query
  })
}

// 查询主数据模型基本信息详细
export function getBase(id) {
  return request({
    url: '/model/base/' + id,
    method: 'get'
  })
}

// 查询模型关系图谱；id 作为可选查询参数包含在 query 中
export function getModelRelationGraph(query = {}) {
  return request({
    url: '/model/base/graph',
    method: 'get',
    params: query
  })
}

// 查询主数据域下除当前模型外的关联模型
export function listRelatedModels(query) {
  return request({
    url: '/model/base/related',
    method: 'get',
    params: query
  })
}

// 新增主数据模型基本信息
export function addBase(data) {
  return request({
    url: '/model/base',
    method: 'post',
    data: data
  })
}

// 修改主数据模型基本信息
export function updateBase(data) {
  return request({
    url: '/model/base',
    method: 'put',
    data: data
  })
}

// 删除主数据模型基本信息
export function delBase(id) {
  return request({
    url: '/model/base/' + id,
    method: 'delete'
  })
}

export function listModelApprovalRecords(id) {
    return request({url: `/model/base/${id}/approval-records`, method: 'get'})
}

/** 按流程实例读取提交时的审批快照。 */
export function getModelApproval(id, params) {
    return request({url: `/model/base/${id}/approval`, method: 'get', params})
}

// 发布主数据模型，并同步主模型及子模型的物理实例
export function publishBase(id, data) {
  return request({
    url: '/model/base/' + id + '/publish',
    method: 'post',
    data
  })
}

// 停用模型，将当前版本设置为封存状态
export function disableBase(id) {
  return request({url: '/model/base/' + id + '/disable', method: 'post'})
}

// 批量操作一次提交整批模型，逐项执行和结果汇总由后端处理。
export function batchPublishBase(data) {
  return request({url: '/model/base/batch/publish', method: 'post', data})
}

export function batchDisableBase(ids) {
  return request({url: '/model/base/batch/disable', method: 'post', data: {ids}})
}

export function batchDeleteBase(ids) {
  return request({url: '/model/base/batch', method: 'delete', data: {ids}})
}

// 查询已发布主数据模型列表
export function listPublishedModels(query) {
  return request({
    url: '/model/published/list',
    method: 'get',
    params: query
  })
}

// 查询已发布模型字段及子模型
export function getPublishedModelStructure(id) {
  return request({ url: `/model/published/${id}/structure`, method: 'get' })
}

// 主数据域 → 模型目录 → 最近一次成功发布的模型（不含空目录）
export function getPublishedModelTree() {
  return request({ url: '/model/published/tree', method: 'get' })
}

// 查询成功发布版本绑定的物化信息，用于发布弹窗回显原数据源
export function getPublishedModelMaterialization(id) {
  return request({
    url: '/model/published/' + id + '/materialization',
    method: 'get'
  })
}
