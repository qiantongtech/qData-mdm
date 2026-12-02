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
 * 目标条件核验结果，与SQL返回状态分开；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelVerificationStatus {
    /**
     * 尚未核验
     */
    PENDING,
    /**
     * 条件已确认满足
     */
    SATISFIED,
    /**
     * 条件已确认不满足
     */
    NOT_SATISFIED,
    /**
     * 核验失败或权限不足，不能当成满足
     */
    UNKNOWN
}

