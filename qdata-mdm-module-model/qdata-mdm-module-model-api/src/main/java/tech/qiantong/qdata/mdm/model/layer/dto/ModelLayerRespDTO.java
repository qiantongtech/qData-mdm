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

package tech.qiantong.qdata.mdm.model.layer.dto;

import lombok.*;

/**
 * 模型目录层级 DTO 对象 MODEL_LAYER
 *
 * @author qdata
 * @date 2026-09-15
 */
@Data
public class ModelLayerRespDTO {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * 主数据域ID，MODEL_PROJECT.ID
     */
    private Long projectId;

    /**
     * 上级模型目录ID；0表示根目录
     */
    private Long parentId;

    /**
     * 模型目录编码
     */
    private String code;

    /**
     * 模型目录名称
     */
    private String name;

    /**
     * 负责人用户ID，关联系统用户。
     */
    private Long responsibleUserId;

    /**
     * 同级目录排序号，按数值从小到大排列，默认0
     */
    private Long sortOrder;

    /**
     * 模型目录的业务分类范围说明
     */
    private String description;

    /**
     * 是否有效；0：无效，1：有效
     */
    private Boolean validFlag;

    /**
     * 删除标志；1：已删除，0：未删除
     */
    private Boolean delFlag;


}
