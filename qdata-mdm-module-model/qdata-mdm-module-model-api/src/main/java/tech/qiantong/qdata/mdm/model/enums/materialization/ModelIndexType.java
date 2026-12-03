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
 * 主键及索引约束的用途分类；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelIndexType {
    /**
     * 主键定义，不重复生成主键索引
     */
    PRIMARY_KEY,
    /**
     * 仅权威表按允许场景生成业务唯一
     */
    UNIQUE,
    /**
     * parent_id、category_id等必要普通索引
     */
    NORMAL
}

