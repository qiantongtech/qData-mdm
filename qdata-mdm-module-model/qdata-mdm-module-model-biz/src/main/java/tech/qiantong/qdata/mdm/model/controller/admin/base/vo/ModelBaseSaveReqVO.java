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
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import javax.validation.groups.ConvertGroup;
import java.util.List;

/**
 * 主数据模型基本信息 创建/修改 Request VO MODEL_BASE
 *
 * @author qdata
 * @date 2026-09-18
 */
@Schema(description = "主数据模型基本信息 Response VO")
@Data
public class ModelBaseSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "模型编码", example = "")
    @NotBlank(message = "模型编码不能为空")
    @Size(max = 64, message = "模型编码长度不能超过64个字符")
    @Pattern(regexp = "[A-Za-z0-9_]*", message = "模型编码支持英文字母、数字和下划线")
    private String code;

    @Schema(description = "模型名称", example = "")
    @NotBlank(message = "模型名称不能为空")
    @Size(max = 64, message = "模型名称长度不能超过64个字符")
    @Pattern(regexp = "[\u4e00-\u9fa5A-Za-z0-9_-]*", message = "模型名称支持中文、英文字符、数字、下划线和短横线")
    private String name;

    /**
     * 模型图标路径，空字符串表示使用对应类型的默认图标。
     */
    private String icon;

    /**
     * 负责人用户ID，名称与联系方式由前端公共用户列表匹配。
     */
    private Long responsibleUserId;

    @Schema(description = "所属主数据域", example = "")
    private Long projectId;

    @Schema(description = "所属模型目录", example = "")
    private Long layerId;

    @Schema(description = "模型类型", example = "")
    @Size(max = 512, message = "模型类型长度不能超过512个字符")
    private String type;

    /**
     * 打开编辑页时的版本 ID。保存时与当前版本指针比对，防止覆盖后续修订。
     */
    @Schema(description = "版本id", example = "")
    private Long versionId;

    /**
     * 同一版本从草稿或修订中转为已发布时 ID 不变，需同时核对编辑时的状态。
     */
    @Schema(description = "打开编辑页时的版本状态，用于识别编辑期间同一版本已发布的情况")
    private Long expectedVersionStatus;

    @Schema(description = "模型业务说明", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "上级模型", example = "")
    private Long parentId;

    @Schema(description = "逻辑删除标志", example = "")
    private Boolean delFlag;

    /**
     * 本次提交的字段集合。修改时 null 表示不处理字段，空列表表示移除全部字段。
     */
    @Schema(description = "模型字段")
    @Valid
    @ConvertGroup(to = ModelColumnSaveReqVO.Required.class)
    private List<ModelColumnSaveReqVO> fields;

    @Schema(description = "子模型")
    @Valid
    private List<ModelBaseSaveReqVO> subModels;

    public void setCode(String code) {
        this.code = code == null ? null : code.trim();
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }
}
