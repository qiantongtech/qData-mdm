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
 * 发布记录变化汇总；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelPublishChangeStatus {
    /**
     * 首次发布，还没有上次发布成功的结构
     */
    FIRST_PUBLISH,
    /**
     * 存在物理结构变化
     */
    STRUCTURE_CHANGE,
    /**
     * 只有名称、描述、展示等元数据变化
     */
    METADATA_ONLY,
    /**
     * 只有业务停用或逻辑删除变化
     */
    DISABLE,
    /**
     * 包含多类变化
     */
    MIXED,
    /**
     * 完整比较后没有变化
     */
    NO_CHANGE
}

