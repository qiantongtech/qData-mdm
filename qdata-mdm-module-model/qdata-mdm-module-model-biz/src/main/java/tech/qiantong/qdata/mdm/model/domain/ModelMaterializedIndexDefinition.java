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
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelIndexType;

import java.util.ArrayList;
import java.util.List;

/**
 * 完整主键及索引定义，用来比较上次成功结构与本次结构、生成SQL并核对实际数据库。
 */
@Data
@NoArgsConstructor
public class ModelMaterializedIndexDefinition {

    /**
     * 按规则稳定ID或固定用途标识匹配，不能只按索引名匹配
     */
    private String stableKey;

    /**
     * 实际索引或约束名称
     */
    private String indexName;

    /**
     * 主键、唯一或普通索引
     */
    private ModelIndexType indexType;

    /**
     * 有序列稳定标识；业务列使用FIELD:id，系统列使用SYSTEM:key
     */
    private List<String> columnKeys = new ArrayList<>();

    /**
     * 对应的物理列名，顺序与columnKeys一致
     */
    private List<String> columnNames = new ArrayList<>();

    /**
     * 主键是否已经包含在建表SQL中，避免重复创建
     */
    private Boolean includedInCreateTable = Boolean.FALSE;
}

