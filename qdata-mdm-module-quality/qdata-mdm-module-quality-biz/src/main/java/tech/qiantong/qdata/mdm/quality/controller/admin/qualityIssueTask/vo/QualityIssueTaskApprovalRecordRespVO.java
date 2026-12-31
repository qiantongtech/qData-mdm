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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 整改审批记录 Response VO
 *
 * @author qdata
 */
@Schema(description = "整改审批记录 Response VO")
@Data
public class QualityIssueTaskApprovalRecordRespVO {

    /**
     * 仅当用户有权查看本次详情时提供，与 processInstanceId 一致。
     */
    @Schema(description = "申请编号：本次提交的流程实例 ID")
    private String requestNo;

    /**
     * 当前用户可见的在审节点，已结束或无权查看的流程不填充。
     */
    @Schema(description = "当前审批节点")
    private String currentNode;

    /**
     * 整改业务侧生成的单号，不用于关联流程实例或校验办理权限。
     */
    @Schema(description = "业务审批单号，不作为流程任务 ID 使用")
    private String approvalNo;

    @Schema(description = "申请人名称")
    private String applicantName;

    @Schema(description = "申请人手机号")
    private String applicantPhone;

    @Schema(description = "申请时间")
    private Date applyTime;

    @Schema(description = "审批状态（1 审批中，2 已通过，3 已驳回，4 已撤回）")
    private String status;

    @Schema(description = "审批意见")
    private String opinion;

    @Schema(description = "审批结束时间")
    private Date endTime;

    @Schema(description = "当前用户是否可以查看审批详情")
    private boolean viewable;

    @Schema(description = "流程实例 ID，当前用户可查看详情时返回")
    private String processInstanceId;

    @Schema(description = "当前用户有权查看的流程任务 ID，按业务权限查看时为空")
    private String taskId;
}
