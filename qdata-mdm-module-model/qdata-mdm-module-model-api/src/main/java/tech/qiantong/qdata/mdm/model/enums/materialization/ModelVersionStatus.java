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

package tech.qiantong.qdata.mdm.model.enums.materialization;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 现有MODEL_VERSION.STATUS业务状态；只判断当前版本，不因历史版本封存而停用当前模型。
 */
@Getter
@RequiredArgsConstructor
public enum ModelVersionStatus {
    /**
     * 未发布草稿。
     */
    DRAFT(0L),
    /**
     * 已发布。
     */
    PUBLISHED(1L),
    /**
     * 修订中，其他模块仍读取上次成功发布。
     */
    REVISING(2L),
    /**
     * 封存，即当前模型停用。
     */
    SEALED(3L),
    /**
     * 业务逻辑删除，物理表和历史数据保留。
     */
    DELETED(4L),
    /**
     * 模型定义的展示和筛选状态。审批期间保留数据库里的实际版本状态。
     */
    APPROVING(5L);

    /**
     * 对应现有数据库数字状态，不使用枚举序号。
     */
    private final Long status;

    /**
     * 将现有数字状态转换为发布领域使用的业务版本状态。
     *
     * @param status MODEL_VERSION.STATUS值
     * @return 对应模型版本状态
     * @throws IllegalArgumentException 状态为空或不是已定义数字时抛出
     */
    public static ModelVersionStatus fromStatus(Long status) {
        for (ModelVersionStatus value : values()) {
            if (value.status.equals(status)) {
                return value;
            }
        }
        throw new IllegalArgumentException();
    }
}
