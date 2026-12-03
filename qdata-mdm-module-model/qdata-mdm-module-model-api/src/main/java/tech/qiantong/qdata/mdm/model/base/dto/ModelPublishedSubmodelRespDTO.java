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

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 成功发布配置中的一个直接子模型，不提供更深层级或物化信息。
 */
@Data
public class ModelPublishedSubmodelRespDTO {
    /**
     * 子模型自身ID。
     */
    private Long id;
    /**
     * 所属主模型ID。
     */
    private Long parentId;
    /**
     * 成功发布时的子模型编码。
     */
    private String code;
    /**
     * 成功发布时的子模型名称。
     */
    private String name;
    /**
     * 成功发布时的模型类型。
     */
    private String type;
    /**
     * 成功发布时的说明。
     */
    private String description;
    /**
     * 正常使用的子模型字段，逻辑删除字段不返回。
     */
    private List<ModelPublishedColumnRespDTO> fields = new ArrayList<>();
}
