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
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelSchemaObjectType;
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelTableRole;

/**
 * 差异及步骤的稳定对象定位；编码和物理名称只是属性，不作为身份。
 */
@Data
@NoArgsConstructor
public class ModelSchemaObjectRef {

    /**
     * 对象类型
     */
    private ModelSchemaObjectType objectType;

    /**
     * 当前模型节点ID
     */
    private Long modelId;

    /**
     * 主模型为0，子模型为所属主模型ID
     */
    private Long parentId;

    /**
     * 来源或权威；纯模型配置变化可为空
     */
    private ModelTableRole tableRole;

    /**
     * 模型/表使用固定用途，业务列FIELD:id、系统列SYSTEM:key，索引用规则ID或用途
     */
    private String objectKey;

    /**
     * 对应物理表名
     */
    private String tableName;

    /**
     * 涉及列时的物理列名
     */
    private String columnName;

    /**
     * 涉及索引时的物理索引名
     */
    private String indexName;
}

