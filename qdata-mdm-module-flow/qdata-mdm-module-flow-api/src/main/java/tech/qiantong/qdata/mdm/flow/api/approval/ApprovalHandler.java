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

package tech.qiantong.qdata.mdm.flow.api.approval;

import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;

/**
 * 审批结束回调（SPI）：每个需要审批的业务实现一个并注册为 Spring Bean，新增业务无需改动框架。
 * <p>
 * 约定：
 * <ul>
 *     <li>在审批事务<b>提交之后</b>、在独立线程中调用：没有登录态，不要使用 SecurityUtils；</li>
 *     <li><b>至少一次</b>：抛异常视为失败并自动退避重试，所以必须幂等。推荐写法是带前置条件的更新：
 *     {@code update ... set status = 已通过 where id = ? and status = 审批中 and process_instance_id = ?}，
 *     既天然幂等，也能挡住“撤销后重新提交”时旧流程的迟到回调；</li>
 *     <li>回调在自己的事务里执行（方法上加 @Transactional），与审批事务无关。</li>
 * </ul>
 * 每个 bizType 只能有一个处理器，重复时启动失败。
 *
 * @author qdata
 */
public interface ApprovalHandler {

    /**
     * 业务类型，全局唯一，建议 模块_业务 的大写形式，如 MODEL_PUBLISH
     */
    String bizType();

    /**
     * 业务名称，用于“审批配置”页面展示
     */
    default String bizName() {
        return bizType();
    }

    /**
     * 供审批工作台选择详情组件。共用详情的业务可以返回同一个类型。
     */
    default String detailType() {
        return bizType();
    }

    /**
     * 审批通过
     */
    default void onApproved(ApprovalRespDTO approval) {
    }

    /**
     * 审批驳回
     */
    default void onRejected(ApprovalRespDTO approval) {
    }

    /**
     * 审批被撤销
     */
    default void onCancelled(ApprovalRespDTO approval) {
    }
}
