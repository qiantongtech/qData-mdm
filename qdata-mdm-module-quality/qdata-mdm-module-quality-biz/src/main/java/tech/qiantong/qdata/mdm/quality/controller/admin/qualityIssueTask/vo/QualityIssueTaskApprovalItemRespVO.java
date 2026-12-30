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

/**
 * 整改审批明细 Response VO
 *
 * @author qdata
 */
@Schema(description = "整改审批明细 Response VO")
@Data
public class QualityIssueTaskApprovalItemRespVO {

    @Schema(description = "主数据记录 ID")
    private String masterRecordId;

    @Schema(description = "主数据记录编码")
    private String masterCode;

    /**
     * 按任务模型的名称字段读取的主数据展示值，与记录编码分别保存。
     */
    @Schema(description = "主数据记录名称")
    private String masterName;

    /**
     * 送审问题项的失败原因，用于和整改前后值对照。
     */
    @Schema(description = "问题描述")
    private String failReason;

    /**
     * 问题项在提交时的整改状态，不随审批流转改变；旧版有效送审项按已整改处理。
     */
    @Schema(description = "提交时的问题项整改状态")
    private String taskStatus;

    @Schema(description = "问题字段名称")
    private String fieldName;

    @Schema(description = "质量规则类型")
    private String ruleType;

    @Schema(description = "整改前值")
    private String beforeValue;

    @Schema(description = "整改后值")
    private String afterValue;

    @Schema(description = "整改说明")
    private String requirement;
}
