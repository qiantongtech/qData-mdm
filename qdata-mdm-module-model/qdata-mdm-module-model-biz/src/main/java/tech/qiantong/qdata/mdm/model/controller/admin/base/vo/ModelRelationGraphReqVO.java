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

package tech.qiantong.qdata.mdm.model.controller.admin.base.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "模型关系图谱查询 Request VO")
public class ModelRelationGraphReqVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "起始模型 ID；为空时按其他查询条件选择起始模型")
    private Long id;

    @Schema(description = "模型名称，支持模糊查询")
    private String name;

    @Schema(description = "模型编码")
    private String code;

    @Schema(description = "数据域 ID")
    private Long projectId;

    @Schema(description = "模型目录 ID，包含后代目录")
    private Long layerId;

    @Schema(description = "关系类型；CHILD：主子关系，REFERENCE：引用关系；为空：全部关系")
    private String relationType;
}
