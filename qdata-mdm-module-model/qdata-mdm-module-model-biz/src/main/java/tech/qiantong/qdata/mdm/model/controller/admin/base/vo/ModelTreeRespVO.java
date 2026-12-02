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
import java.util.ArrayList;
import java.util.List;

/** 模型树固定三层：主数据域、模型目录、已发布主模型。 */
@Data
@Schema(description = "已发布模型树节点")
public class ModelTreeRespVO {
    @Schema(description = "当前域、目录或模型的原始ID")
    private Long id;
    @Schema(description = "父节点的原始ID，主数据域为空")
    private Long parentId;
    @Schema(description = "节点类型：project、layer、model")
    private String nodeType;
    private String name;
    @Schema(description = "主数据域图标路径，未上传时为空")
    private String icon;
    private String code;
    private Long projectId;
    private Long layerId;
    @Schema(description = "模型节点的真实模型ID")
    private Long modelId;
    private Long instanceId;
    private Long versionId;
    private String versionNo;
    private List<ModelTreeRespVO> children = new ArrayList<>();
}
