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

// 来源数据页面接口
export function listSourceData(query) {
  return request({
    url: '/ingest/source-data/list',
    method: 'get',
    params: query
  })
}

/** 获取来源数据左侧的主数据域、模型目录和模型树。 */
export function getSourceDataModelTree() {
  return request({
    url: '/ingest/source-data/model-tree',
    method: 'get'
  })
}

export function getSourceDataModelColumns(modelId) {
  return request({
    url: '/ingest/source-data/model/' + modelId + '/columns',
    method: 'get'
  })
}

export function getSourceDataDetail(id, modelId) {
  return request({
    url: '/ingest/source-data/' + id,
    method: 'get',
    params: { modelId }
  })
}

export function deleteSourceData(id, modelId) {
  return request({
    url: '/ingest/source-data/' + id,
    method: 'delete',
    params: { modelId }
  })
}
