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
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelPublishChangeStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 保存本次新结构、上次成功的旧结构及两者的全部差异，供后续校验和生成SQL使用。
 */
@Data
@NoArgsConstructor
public class ModelPublishStructureDiff {

    /**
     * 上次成功发布实例ID，首次为空
     */
    private Long baseInstanceId;

    /**
     * 上次成功完整结构，首次为空结构
     */
    private ModelMaterializedStructure beforeStructure = new ModelMaterializedStructure();

    /**
     * 本次完整新结构，包含需要保留的旧物理对象
     */
    private ModelMaterializedStructure afterStructure = new ModelMaterializedStructure();

    /**
     * 本次发布变化汇总
     */
    private ModelPublishChangeStatus changeStatus;

    /**
     * 完整对象变化列表
     */
    private List<ModelSchemaObjectChange> changes = new ArrayList<>();
}

