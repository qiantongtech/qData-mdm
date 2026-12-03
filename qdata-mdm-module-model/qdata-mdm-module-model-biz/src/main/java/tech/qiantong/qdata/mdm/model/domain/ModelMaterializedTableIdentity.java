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

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelTableRole;

/**
 * 用“模型ID＋来源/权威角色”识别同一张表，可作为Map的键；表名变化后仍能找到旧表。
 */
@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ModelMaterializedTableIdentity {
    /**
     * 当前节点模型ID，不是统一写根模型ID。
     */
    Long modelId;
    /**
     * 来源和权威具有不同表身份。
     */
    ModelTableRole tableRole;

    /**
     * 使用节点模型ID及角色建立稳定身份，不包含可修改的物理表名。
     *
     * @param modelId   当前节点模型ID，必须为正数
     * @param tableRole 来源或权威角色，不得为空
     * @return 可作为Map键的不可变身份
     * @throws IllegalArgumentException 模型ID或角色缺失、不合法时抛出
     */
    public static ModelMaterializedTableIdentity of(Long modelId, ModelTableRole tableRole) {
        // 同一个模型会有来源和权威两张表，因此模型ID和表角色都要有，缺一项就无法准确识别。
        if (modelId == null || modelId <= 0 || tableRole == null) {
            throw new IllegalArgumentException("物化表身份必须包含有效模型ID及表角色");
        }
        return new ModelMaterializedTableIdentity(modelId, tableRole);
    }
}
