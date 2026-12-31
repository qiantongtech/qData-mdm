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
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import java.util.List;

/**
 * 主数据模型基本信息 Request VO 对象 MODEL_BASE
 *
 * @author qdata
 * @date 2026-09-18
 */
@Schema(description = "主数据模型基本信息 Request VO")
@Data
public class ModelBasePageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "模型编码，例如MDM_SUPPLIER；业务上要求系统内唯一", example = "")
    private String code;

    @Schema(description = "模型名称", example = "")
    private String name;

    @Schema(description = "负责人用户ID")
    private Long responsibleUserId;

    @Schema(description = "所属主数据域ID，关联MODEL_PROJECT.ID", example = "")
    private Long projectId;

    @Schema(description = "所属模型目录ID，关联MODEL_LAYER.ID；目录必须属于PROJECT_ID对应的主数据域", example = "")
    private Long layerId;

    @Schema(description = "是否包含当前模型目录的全部后代目录，默认否")
    private Boolean includeDescendantLayers;

    /**
     * 服务端按当前目录展开的查询范围，每次查询重新计算。
     */
    @Schema(hidden = true)
    private List<Long> scopeLayerIds;

    @Schema(description = "模型类型；0：普通模型，1：分类模型", example = "")
    private String type;

    @Schema(description = "版本id", example = "")
    private Long versionId;

    @Schema(description = "模型业务说明", example = "")
    private String description;

    @Schema(description = "上级模型ID；0表示主模型", example = "")
    private Long parentId;

    @Schema(description = "逻辑删除标志；0：未删除，1：已删除", example = "")
    private Boolean delFlag;

    /**
     * 按模型定义页的展示状态筛选。当前版本有在途申请时命中 5，不再命中原版本状态。
     */
    @Schema(description = "模型状态；0：草稿，1：已发布，2：修订中，3：已封存，4：已删除，5：审批中")
    private Long status;

}
