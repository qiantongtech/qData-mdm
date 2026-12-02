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

package tech.qiantong.qdata.mdm.model.base.dto;

import lombok.*;
import tech.qiantong.qdata.mdm.model.layer.dto.ModelLayerRespDTO;

import java.util.List;

/**
 * 主数据模型基本信息 DTO 对象 MODEL_BASE
 *
 * @author qdata
 * @date 2026-09-18
 */
@Data
public class ModelBaseRespDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主数据模型主键ID，数据库自增生成
     */
    private Long id;

    /**
     * 模型编码，例如MDM_SUPPLIER；业务上要求系统内唯一
     */
    private String code;

    /**
     * 模型名称
     */
    private String name;

    /**
     * 模型图标路径，空字符串表示使用对应类型的默认图标。
     */
    private String icon;

    /**
     * 负责人用户ID，名称与联系方式由前端公共用户列表匹配。
     */
    private Long responsibleUserId;

    /**
     * 所属主数据域ID，关联MODEL_PROJECT.ID
     */
    private Long projectId;

    /**
     * 所属主数据域名称。
     */
    private String projectName;

    /**
     * 所属主数据域图标。
     */
    private String projectIcon;

    /**
     * 所属模型目录ID，关联MODEL_LAYER.ID；目录必须属于PROJECT_ID对应的主数据域
     */
    private Long layerId;

    /**
     * 模型目录路径，按顶层目录到直接所属目录的顺序返回。
     */
    private List<ModelLayerRespDTO> layers;

    /**
     * 模型类型；0：普通模型，1：分类模型
     */
    private String type;

    /**
     * 当前正式生效版本号，草稿模型尚未发布时为空，修订中仍保存当前正式版本号
     */
    private Long versionId;

    /**
     * 当前版本，与模型定义列表使用相同的版本状态。
     */
    private ModelVersionRespDTO version;

    /**
     * 最近成功发布的版本，修订中仍展示该版本号。
     */
    private ModelVersionRespDTO releaseVersion;

    /**
     * 模型业务说明
     */
    private String description;

    /**
     * 逻辑删除标志：0未删除，1已删除
     */
    private Boolean delFlag;

    /**
     * 最近一次成功发布记录ID，仅由发布成功流程维护
     */
    private Long publishedInstanceId;
}
