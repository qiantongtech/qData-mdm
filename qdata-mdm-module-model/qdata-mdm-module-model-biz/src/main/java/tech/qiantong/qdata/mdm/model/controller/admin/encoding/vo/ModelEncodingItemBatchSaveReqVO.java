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
package tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 编码方案规则段批量保存 Request VO。
 */
@Schema(description = "编码方案规则段批量保存 Request VO")
@Data
public class ModelEncodingItemBatchSaveReqVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "编码版本ID不能为空")
    @Schema(description = "编码版本ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long encodingVersionId;

    @Valid
    @NotNull(message = "规则段列表不能为空")
    @Schema(description = "按生成顺序排列的规则段", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ModelEncodingItemSaveReqVO> items = new ArrayList<>();
}
