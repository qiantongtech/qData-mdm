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

package tech.qiantong.qdata.mdm.flow.api.approval.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalSubmitSourceEnum;

import java.util.HashMap;
import java.util.Map;

/**
 * 提交审批入参
 *
 * @author qdata
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalSubmitReqDTO {

    /**
     * 业务类型（必填），与 {@link tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler#bizType()} 对应，
     * 决定使用哪个审批流程（在“审批配置”里绑定）以及回调哪个处理器
     */
    private String bizType;

    /**
     * 业务主键（必填）
     */
    private String bizId;

    /**
     * 发起人用户 id；为空取当前登录用户
     */
    private Long starterUserId;

    /**
     * 提交来源，业务模块默认登记为系统提交
     */
    @Builder.Default
    private ApprovalSubmitSourceEnum submitSource = ApprovalSubmitSourceEnum.SYSTEM;

    /**
     * 发起人显示名，为空时使用当前登录用户昵称
     */
    private String starterName;

    /**
     * 流程表单数据：key 为流程表单字段 id，审批人在审批页面看到的就是这些字段
     */
    @Builder.Default
    private Map<String, Object> formData = new HashMap<>();

    /**
     * 兼容原有构造方式，提交来源默认登记为系统提交
     */
    public ApprovalSubmitReqDTO(String bizType, String bizId, Long starterUserId, Map<String, Object> formData) {
        this(bizType, bizId, starterUserId, ApprovalSubmitSourceEnum.SYSTEM, null, formData);
    }
}
