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

/** 查询已成功发布的模型，供分发任务选择正式模型。 */
export function listPublishedModels(query) {
  return request({ url: '/model/published/list', method: 'get', params: query })
}

/** 按模型 ID 读取成功发布的模型详情。 */
export function getPublishedModel(modelId) {
  return request({ url: `/model/published/${modelId}`, method: 'get' })
}

/** 读取已发布模型的字段结构，供分发映射和筛选使用。 */
export function getPublishedModelStructure(modelId) {
  return request({ url: `/model/published/${modelId}/structure`, method: 'get' })
}
