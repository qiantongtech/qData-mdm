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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import static tech.qiantong.qdata.mdm.quality.enums.task.QualityIssueTaskConstants.APPROVAL_BIZ_TYPE;

/**
 * 单个整改任务的历次审批记录筛选条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class QualityIssueTaskApprovalPageReqVO extends PageParam {
    /**
     * 按流程实例 ID 做不区分大小写的子串匹配，不使用整改任务编号或业务审批单号。
     */
    @Size(max = 100, message = "申请编号不能超过100字")
    private String requestNo;

    /**
     * 公共审批记录表传入的操作类型，仅允许整改审批或不筛选。
     */
    @Pattern(regexp = "^$|" + APPROVAL_BIZ_TYPE, message = "操作类型无效")
    private String changeType;

    /**
     * 流程审批状态：1 审批中、2 已通过、3 已驳回、4 已撤销。不是整改任务状态。
     */
    @Pattern(regexp = "^$|[1-4]", message = "审批状态无效")
    private String approvalStatus;
}
