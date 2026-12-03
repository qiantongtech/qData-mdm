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
import { listPublishedModels } from '@/api/model/base/base';

// 数据服务与字段配置由后端作为一个整体保存。
export function listService(params) {
  return request({ url: '/dist/service/list', method: 'get', params });
}

export function getService(id) {
  return request({ url: `/dist/service/${id}`, method: 'get' });
}

export function addService(data) {
  return request({ url: '/dist/service', method: 'post', data });
}

export function updateService(data) {
  return request({ url: '/dist/service', method: 'put', data });
}

// 启停只提交服务ID及状态，避免覆盖基本信息和字段配置。
export function changeServiceStatus(data) {
  return request({ url: '/dist/service/status', method: 'put', data });
}

export function deleteService(ids) {
  return request({ url: `/dist/service/${ids.join(',')}`, method: 'delete' });
}

// 下拉框需要完整的已发布模型列表，使用不分页参数一次获取。
export async function listServiceModels() {
  const response = await listPublishedModels({ pageNum: 1, pageSize: -1 });
  return response.data.rows || [];
}
