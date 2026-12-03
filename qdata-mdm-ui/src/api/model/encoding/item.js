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

// 按编码版本分页查询规则段，用于进入规则配置页时回显数据库数据。
export function listEncodingItems(query) {
  return request({
    url: '/model/encoding/item/list',
    method: 'get',
    params: query
  })
}

// 查询有效编码规则段，参数和返回结构与 listEncodingItems 一致。
export function listValidEncodingItems(query) {
  return request({
    url: '/model/encoding/item/valid-list',
    method: 'get',
    params: query
  })
}

// 新增单个规则段，保留给其他需要单条提交的页面使用。
export function addEncodingItem(data) {
  return request({
    url: '/model/encoding/item',
    method: 'post',
    data
  })
}

// 修改单个规则段，保留给其他需要单条提交的页面使用。
export function updateEncodingItem(data) {
  return request({
    url: '/model/encoding/item',
    method: 'put',
    data
  })
}

// 将当前版本的整套规则段一次性提交，由后端在同一事务内完成增、改、删和排序。
export function saveEncodingItems(data) {
  return request({
    url: '/model/encoding/item/batch',
    method: 'put',
    data
  })
}

// 按规则段 ID 删除数据，保留给单条删除场景使用。
export function deleteEncodingItems(ids) {
  return request({
    url: `/model/encoding/item/${ids}`,
    method: 'delete'
  })
}
