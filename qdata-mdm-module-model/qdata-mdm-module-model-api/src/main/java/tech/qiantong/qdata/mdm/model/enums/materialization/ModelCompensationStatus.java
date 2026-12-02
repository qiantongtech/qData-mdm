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
 * 实例或步骤的补偿状态；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelCompensationStatus {
    /**
     * 无需补偿
     */
    NOT_REQUIRED,
    /**
     * 等待补偿评估或执行
     */
    PENDING,
    /**
     * 补偿执行或核验中
     */
    RUNNING,
    /**
     * 安全补偿及核验成功
     */
    SUCCEEDED,
    /**
     * 补偿失败
     */
    FAILED,
    /**
     * 不安全或不允许撤销，保留实际效果及原因
     */
    RETAINED
}

