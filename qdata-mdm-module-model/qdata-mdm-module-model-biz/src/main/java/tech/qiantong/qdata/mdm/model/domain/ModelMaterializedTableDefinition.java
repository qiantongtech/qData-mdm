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

package tech.qiantong.qdata.mdm.model.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelTableRole;

import java.util.ArrayList;
import java.util.List;

/**
 * 模型某一角色的完整表定义；表身份由modelId和tableRole共同确定。
 */
@Data
@NoArgsConstructor
public class ModelMaterializedTableDefinition {

    /**
     * 当前节点模型自身ID
     */
    private Long modelId;

    /**
     * 主模型为0，子模型为所属主模型ID
     */
    private Long parentId;

    /**
     * 来源或权威角色
     */
    private ModelTableRole tableRole;

    /**
     * 物理表名，主表及子表分别按已确认命名规则构建
     */
    private String tableName;

    /**
     * 真实物理表注释
     */
    private String tableComment;

    /**
     * 这张表是否还参与正常业务；停用后仍保留实际表及完整结构
     */
    private Boolean enabledFlag = Boolean.TRUE;

    /**
     * 完整列清单，包含停用及业务逻辑删除后的真实列
     */
    private List<ModelMaterializedColumnDefinition> columns = new ArrayList<>();

    /**
     * 完整主键和索引清单，保留已有真实约束
     */
    private List<ModelMaterializedIndexDefinition> indexes = new ArrayList<>();
}

