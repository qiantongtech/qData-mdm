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

package tech.qiantong.qdata.mdm.master.controller.admin.instance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

/**
 * 权威主数据入口分页 Request VO。
 */
@Data
@Schema(description = "权威主数据入口分页 Request VO")
public class MasterInstancePageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主数据域 ID")
    @Positive(message = "主数据域ID必须为正数")
    private Long projectId;

    @Schema(description = "模型目录 ID")
    @Positive(message = "模型目录ID必须为正数")
    private Long layerId;

    @Schema(description = "主数据模型 ID")
    @Positive(message = "主数据模型ID必须为正数")
    private Long modelId;

    @Schema(description = "主数据模型名称")
    @Size(max = 100, message = "模型名称不能超过100字")
    private String name;

    @Schema(description = "主数据模型类型")
    private String type;
}
