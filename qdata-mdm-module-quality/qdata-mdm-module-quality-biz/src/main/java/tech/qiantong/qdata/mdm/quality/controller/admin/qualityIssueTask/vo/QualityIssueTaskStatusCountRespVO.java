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

/** 整改任务独立状态统计。 */
@Data
@Schema(description = "整改任务状态数量")
public class QualityIssueTaskStatusCountRespVO {
    @Schema(description = "全部任务数量，包含历史未知状态")
    private Long allCount = 0L;
    @Schema(description = "待审批任务数量")
    private Long pendingCount = 0L;
    @Schema(description = "审批中任务数量")
    private Long processingCount = 0L;
    @Schema(description = "已驳回任务数量")
    private Long rejectedCount = 0L;
    @Schema(description = "已完成任务数量")
    private Long completedCount = 0L;
    @Schema(description = "已取消任务数量")
    private Long cancelledCount = 0L;
    @Schema(description = "处理中任务数量")
    private Long rectifyingCount = 0L;
}
