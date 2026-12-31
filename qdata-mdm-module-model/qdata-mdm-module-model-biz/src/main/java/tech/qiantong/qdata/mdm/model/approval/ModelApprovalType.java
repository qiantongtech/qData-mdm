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

package tech.qiantong.qdata.mdm.model.approval;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 模型操作与工作流业务类型的对应关系。三类操作分别绑定流程，共用模型审批详情。
 */
@Getter
@RequiredArgsConstructor
public enum ModelApprovalType {
    /**
     * 已发布模型修改，通过后创建修订版。
     */
    UPDATE("MODEL_UPDATE", "模型修改审批"),
    /**
     * 草稿或修订版发布，通过后执行物化。
     */
    PUBLISH("MODEL_PUBLISH", "模型发布审批"),
    /**
     * 已发布模型停用，通过后封存当前版本。
     */
    DISABLE("MODEL_DISABLE", "模型停用审批");

    /**
     * 工作流配置和审批回调使用的业务标识。
     */
    private final String bizType;
    /**
     * 审批配置和申请表单展示的操作名称。
     */
    private final String bizName;
}
