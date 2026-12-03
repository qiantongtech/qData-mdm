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

/**
 * 单个对象的变更类型，不直接授权执行DDL；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelSchemaChangeKind {
    /**
     * 新增对象
     */
    ADDED,
    /**
     * 已有对象属性变化，是否允许由CHANGE校验
     */
    MODIFIED,
    /**
     * 仅业务元数据变化
     */
    METADATA_ONLY,
    /**
     * 模型封存，物理对象保留
     */
    DISABLED,
    /**
     * 配置逻辑删除，物理对象保留
     */
    LOGICALLY_DELETED,
    /**
     * 上次发布成功的对象没有明确停用或删除，却在本次配置中缺失，需要阻止发布
     */
    UNEXPECTED_MISSING
}

