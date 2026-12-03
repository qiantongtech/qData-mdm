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

/**
 * 多源融合接口封装，统一通过项目请求工具调用后端。
 * @author chentangwen
 */
import request from '@/utils/request'

/**
 * 分页查询候选组审核记录。
 * @param {*} query 接口查询条件。
 * @returns {Promise<Object>} 后端接口响应。
 */
export function listMergeReview(query) {
  return request({
    url: '/merge/review/list',
    method: 'get',
    params: query,
  })
}

/**
 * 读取候选组及其来源成员。
 * @param {*} id 业务记录编号。
 * @returns {Promise<Object>} 后端接口响应。
 */
export function getMergeReview(id) {
  return request({
    url: '/merge/review/' + id,
    method: 'get',
  })
}

/**
 * 确认候选组成员属于同一业务对象。
 * @param {*} data 接口提交数据。
 * @returns {Promise<Object>} 后端接口响应。
 */
export function confirmMergeReview(data) {
  return request({
    url: '/merge/review/confirm',
    method: 'post',
    data,
  })
}

/**
 * 暂缓候选组审核。
 * @param {*} data 接口提交数据。
 * @returns {Promise<Object>} 后端接口响应。
 */
export function suspendMergeReview(data) {
  return request({
    url: '/merge/review/suspend',
    method: 'post',
    data,
  })
}

/**
 * 恢复已暂缓候选组的审核。
 * @param {*} data 接口提交数据。
 * @returns {Promise<Object>} 后端接口响应。
 */
export function resumeMergeReview(data) {
  return request({
    url: '/merge/review/resume',
    method: 'post',
    data,
  })
}

/**
 * 删除候选组并释放来源数据。
 * @param {*} id 业务记录编号。
 * @returns {Promise<Object>} 后端接口响应。
 */
export function deleteMergeReview(id) {
  return request({
    url: '/merge/review/' + id,
    method: 'delete',
  })
}
