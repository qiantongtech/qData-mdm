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

import request from '@/utils/request';

// 分页查询指定数据服务的调用记录。
export function listServiceCallLogs(params) {
  return request({ url: '/dist/service-call-logs/list', method: 'get', params });
}

// 根据日志主键获取单次调用详情。
export function getServiceCallLog(id) {
  return request({ url: `/dist/service-call-logs/${id}`, method: 'get' });
}

// 获取近七天调用统计及历史最近一次调用摘要。
export function getServiceCallLogSummary(serviceId) {
  return request({ url: '/dist/service-call-logs/summary', method: 'get', params: { serviceId } });
}
