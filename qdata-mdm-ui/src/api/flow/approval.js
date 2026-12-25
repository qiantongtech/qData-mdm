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

import request from '@/utils/request.js'

// ---------------- 审批配置 ----------------

// 业务类型及其绑定的审批流程
export function listApprovalBizTypes({keepOnRouteChange = false} = {}) {
    return request({
        url: '/flow/approval/config/bizTypes',
        method: 'get',
        // 任务列表切换路由后仍需用业务绑定显示关联业务，允许调用方保留这次请求。
        keepOnRouteChange
    })
}

// 可绑定的审批流程
export function listApprovalFlows() {
    return request({
        url: '/flow/approval/config/flows',
        method: 'get'
    })
}

// 新增自定义业务类型
export function addApprovalConfig(data) {
    return request({url: '/flow/approval/config', method: 'post', data: data})
}

// 修改业务类型的审批配置
export function updateApprovalConfig(data) {
    return request({url: '/flow/approval/config', method: 'put', data: data})
}

// 删除审批配置：自定义业务类型整条删除，内置业务类型清除其审批流程与备注
export function delApprovalConfig(ids) {
    return request({url: '/flow/approval/config/' + ids, method: 'delete'})
}

// 绑定审批流程
export function bindApprovalFlow(data) {
    return request({
        url: '/flow/approval/config/bind',
        method: 'put',
        data: data
    })
}

// 仅解除绑定，不删除业务类型或流程
export function unbindApprovalFlows(ids) {
    return request({url: '/flow/approval/config/unbind', method: 'delete', data: ids})
}

// 重推失败的审批回调
export function retryApprovalNotify(approvalId) {
    return request({
        url: '/flow/approval/config/retryNotify/' + approvalId,
        method: 'post'
    })
}

// ---------------- 审批演示单 ----------------

export function listApprovalDemo(query) {
    return request({
        url: '/flow/approval/demo/list',
        method: 'get',
        params: query
    })
}

export function getApprovalDemo(id) {
    return request({
        url: '/flow/approval/demo/' + id,
        method: 'get'
    })
}

export function addApprovalDemo(data) {
    return request({
        url: '/flow/approval/demo',
        method: 'post',
        data: data
    })
}

export function updateApprovalDemo(data) {
    return request({
        url: '/flow/approval/demo',
        method: 'put',
        data: data
    })
}

export function delApprovalDemo(ids) {
    return request({
        url: '/flow/approval/demo/' + ids,
        method: 'delete'
    })
}

// 提交审批
export function submitApprovalDemo(id) {
    return request({
        url: '/flow/approval/demo/submit/' + id,
        method: 'post'
    })
}

// 撤销审批
export function cancelApprovalDemo(id) {
    return request({
        url: '/flow/approval/demo/cancel/' + id,
        method: 'post'
    })
}

// 审批记录
export function listApprovalDemoApprovals(id) {
    return request({
        url: '/flow/approval/demo/' + id + '/approvals',
        method: 'get'
    })
}
