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

// 维护控件只获取关联模型的发布实例定位信息，不依赖模型定义管理权限。
export function getMasterReferenceModel(modelId) {
  return request({ url: `/master/data/metadata/referenceModel/${modelId}`, method: 'get' })
}

// 页面进入时读取列定义；分页请求只获取记录和统计。
export function getMasterDataMetadata(instanceId, query) {
  return request({ url: `/master/data/metadata/${instanceId}`, method: 'get', params: query })
}

// 来源系统筛选项独立于字段定义、列表数据加载。
export function getMasterSourceSystems(instanceId, query) {
  return request({ url: `/master/data/sourceSystems/${instanceId}`, method: 'get', params: query })
}

// 按当前模型和筛选条件查询正式主数据列表
export function getMasterData(instanceId, query) {
  return request({
    url: `/master/data/${instanceId}`,
    method: 'get',
    params: query
  })
}

// 分类树形表格一次获取完整筛选结果，避免行分页拆开父子节点。
export function getMasterCategoryData(instanceId, query) {
  return request({
    url: `/master/data/category/${instanceId}`,
    method: 'get',
    params: query
  })
}

// 按稳定主数据 ID 查询正式记录，不依赖当前列表页缓存
export function getMasterRecordDetail(instanceId, masterDataId, modelId) {
  return request({
    url: `/master/data/${instanceId}/${masterDataId}`,
    method: 'get',
    params: { modelId }
  })
}

// 查询单条正式主数据关联的子模型定义及选中子模型的分页数据
export function getMasterSubmodels(instanceId, masterDataId, query) {
  return request({
    url: `/master/data/submodels/${instanceId}/${masterDataId}`,
    method: 'get',
    params: query
  })
}

// 新增主记录时查询子模型及可维护字段，不依赖已存在的父记录
export function getMasterSubmodelDefinitions(instanceId, query) {
  return request({
    url: `/master/data/submodelDefinitions/${instanceId}`,
    method: 'get',
    params: query
  })
}

// 查询单条子记录，服务端同时校验主记录和子模型归属
export function getMasterSubmodelRecord(instanceId, masterDataId, submodelId, subRecordId) {
  return request({
    url: `/master/data/submodels/${instanceId}/${masterDataId}/${submodelId}/${subRecordId}`,
    method: 'get'
  })
}

// 查询当前分类模型的分类树
export function getMasterTree(instanceId) {
  return request({
    url: `/master/data/tree/${instanceId}`,
    method: 'get'
  })
}

// 一次读取普通模型的分类字段、目标模型名称和完整导航树。
export function getMasterClassifications(instanceId, query) {
  return request({ url: `/master/data/classifications/${instanceId}`, method: 'get', params: query })
}

// 分类控件完整选项，避免从普通列表第一页拼接分类树。
export function getMasterClassificationOptions(instanceId, query) {
  return request({ url: `/master/data/classificationOptions/${instanceId}`, method: 'get', params: query })
}
