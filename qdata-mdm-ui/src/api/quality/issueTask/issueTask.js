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

// 查询问题整改任务列表
export function listQualityIssueTask(query) {
  return request({
    url: '/quality/qualityIssueTask/list',
    method: 'get',
    params: query
  })
}

/**
 * 统计各状态的整改任务数量。
 * @param {Object} query 筛选条件
 * @returns {Promise<Object>} 任务状态统计
 */
export function getQualityIssueTaskStatusCount(query) {
  return request({
    url: '/quality/qualityIssueTask/statusCount',
    method: 'get',
    params: query
  })
}

// 查询问题整改任务详细
export function getQualityIssueTask(id) {
  return request({
    url: '/quality/qualityIssueTask/' + id,
    method: 'get'
  })
}

// 新增问题整改任务
export function addQualityIssueTask(data) {
  return request({
    url: '/quality/qualityIssueTask',
    method: 'post',
    data: data
  })
}

// 修改问题整改任务
export function updateQualityIssueTask(data) {
  return request({
    url: '/quality/qualityIssueTask',
    method: 'put',
    data: data
  })
}

/**
 * 提交整改任务审批：待审批 → 审批中。
 * @param {number|string} id 整改任务 ID
 * @returns {Promise<Object>} 接口响应
 */
export function submitQualityIssueTaskApproval(id) {
  return request({
    url: '/quality/qualityIssueTask/' + id + '/submitApproval',
    method: 'put'
  })
}

/**
 * 撤回整改任务审批：审批中 → 待审批。
 * @param {number|string} id 整改任务 ID
 * @returns {Promise<Object>} 接口响应
 */
export function withdrawQualityIssueTaskApproval(id) {
  return request({
    url: '/quality/qualityIssueTask/' + id + '/withdrawApproval',
    method: 'put'
  })
}

// 删除问题整改任务
export function delQualityIssueTask(ids) {
  return request({
    url: '/quality/qualityIssueTask/' + ids,
    method: 'delete'
  })
}

/** 读取指定流程实例提交时的整改审批快照。 */
export function getQualityIssueTaskApprovalDetail(id, params) {
    return request({
        url: '/quality/issueTask/' + id + '/approval-detail',
        method: 'get',
        params
    })
}

/** 分页查询整改任务的历次审批记录。 */
export function listQualityIssueTaskApprovalRecords(id, params) {
    return request({
        url: '/quality/issueTask/' + id + '/approval-records',
        method: 'get',
        params
    })
}
