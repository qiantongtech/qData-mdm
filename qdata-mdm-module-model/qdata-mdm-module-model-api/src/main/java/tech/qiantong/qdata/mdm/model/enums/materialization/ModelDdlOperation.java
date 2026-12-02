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
 * 允许规划的正向DDL种类，不包含业务停用删除DDL；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelDdlOperation {
    /**
     * 创建新物理表，主键优先包含在CREATE中
     */
    CREATE_TABLE,
    /**
     * 已有表新增列
     */
    ADD_COLUMN,
    /**
     * 按批准属性扩大已有字符串长度
     */
    EXPAND_COLUMN,
    /**
     * 已有业务列从必填改为可空。
     */
    RELAX_COLUMN,
    /**
     * 仅设置或清除已有业务列的静态默认值，不更新历史行。
     */
    ALTER_DEFAULT,
    /**
     * 按表角色及批准变更创建必要索引
     */
    CREATE_INDEX,
    /**
     * 首次建表或新增列附带的物理注释，不用于已有中文名等元数据修改。
     */
    COMMENT
}

