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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import static tech.qiantong.qdata.mdm.quality.enums.task.QualityIssueTaskConstants.NOTE_MAX_LENGTH;

/**
 * 整改任务明细状态操作请求。
 */
@Schema(description = "整改任务明细操作请求")
@Data
public class QualityIssueTaskInfoSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "整改问题项不能为空")
    @Positive(message = "整改问题项编号必须为正数")
    @Schema(description = "整改任务明细 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @NotNull(message = "目标状态不能为空")
    @Pattern(regexp = "[23]", message = "仅支持开始整改和完成整改")
    @Schema(description = "问题项目标状态：2 整改中，3 已整改")
    private String status;

    @Size(max = NOTE_MAX_LENGTH, message = "整改说明长度不能超过512个字符")
    @Schema(description = "整改说明，选填")
    private String requirement;

}
