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
 * 整改任务下发的问题项及对应任务行。
 */
@Data
@Schema(description = "整改任务问题项")
public class QualityIssueTaskIssueItemRespVO {

    @Schema(description = "问题项 ID")
    private Long id;

    @Schema(description = "整改任务明细 ID")
    private Long taskInfoId;

    @Schema(description = "质量问题 ID")
    private Long issueId;

    @Schema(description = "质量问题编号")
    private String issueCode;

    @Schema(description = "质量规则 ID")
    private Long qualityRuleId;

    @Schema(description = "主数据记录 ID")
    private Long masterRecordId;

    @Schema(description = "模型字段 ID")
    private Long modelColumnId;

    @Schema(description = "该问题项的整改状态")
    private String taskStatus;

    @Schema(description = "整改时间")
    private Date rectificationTime;

    @Schema(description = "整改说明")
    private String requirement;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新人用户 ID")
    private Long updaterId;

    @Schema(description = "更新人手机号")
    private String updaterPhone;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "质量规则名称")
    private String qualityRuleName;

    @Schema(description = "质量规则类型")
    private String ruleType;

    @Schema(description = "问题字段名称")
    private String modelColumnName;

    @Schema(description = "主数据记录编码")
    private String masterCode;

    @Schema(description = "主数据记录名称")
    private String masterName;
}
