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

// 查询当前主数据已生效的业务变更；状态变更由独立页签处理
export function getMasterChangeList(instanceId, masterDataId, query) {
  return request({
    url: `/master/change/list/${instanceId}/${masterDataId}`,
    method: 'get',
    params: query
  })
}

// 查询变更前后快照及按原始 JSON 计算的字段差异
export function getMasterChangeSnapshot(instanceId, masterDataId, changeId) {
  return request({
    url: `/master/change/snapshot/${instanceId}/${masterDataId}/${changeId}`,
    method: 'get'
  })
}
