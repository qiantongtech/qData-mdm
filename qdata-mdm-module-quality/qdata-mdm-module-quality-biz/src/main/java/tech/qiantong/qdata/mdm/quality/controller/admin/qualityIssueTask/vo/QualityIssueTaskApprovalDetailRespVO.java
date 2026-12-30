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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 整改审批快照 Response VO
 *
 * @author qdata
 */
@Schema(description = "整改审批快照 Response VO")
@Data
public class QualityIssueTaskApprovalDetailRespVO {

    /**
     * 对外展示本次送审的流程实例 ID，同一整改任务重新送审后编号不同。
     */
    @Schema(description = "申请编号：本次提交的流程实例 ID")
    private String requestNo;

    @Schema(description = "整改任务编号")
    private String taskNo;

    @Schema(description = "整改任务名称")
    private String taskName;

    /**
     * 整改任务所属的主数据模型 ID，按字符串传输；旧快照可从任务补齐。
     */
    @Schema(description = "主数据模型ID")
    private String modelId;

    @Schema(description = "主数据模型名称")
    private String modelName;

    @Schema(description = "主数据模型编码")
    private String modelCode;

    @Schema(description = "主数据模型版本")
    private String modelVersion;

    /**
     * 名称列的表头，只有模型中能唯一确定名称字段时才返回。
     */
    @Schema(description = "主数据名称字段的显示名")
    private String masterNameLabel;

    /**
     * 与整改问题关联的质量任务名称列表。空列表表示没有关联项，null 用于识别旧版快照。
     */
    @Schema(description = "关联质量任务")
    private List<String> qualityTaskNames;

    /**
     * 整改任务的优先级：1 高、2 中、3 低。
     */
    @Schema(description = "优先级")
    private Long priority;

    /**
     * 整改负责人姓名，可能与本次提交审批的申请人不同。
     */
    @Schema(description = "整改负责人")
    private String assigneeName;

    /**
     * 整改负责人的联系电话，与申请人的联系方式分别展示。
     */
    @Schema(description = "整改负责人电话")
    private String assigneePhone;

    /**
     * 整改任务的下发时间，不是本次送审时间。
     */
    @Schema(description = "下发时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 任务要求完成整改的截止时间，不是实际完成时间。
     */
    @Schema(description = "整改期限")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date rectificationTime;

    @Schema(description = "提交审批时的整改明细")
    private List<QualityIssueTaskApprovalItemRespVO> items;
}
