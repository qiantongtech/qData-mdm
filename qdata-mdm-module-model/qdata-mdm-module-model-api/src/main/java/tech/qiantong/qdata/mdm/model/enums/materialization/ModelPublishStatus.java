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
 * 发布实例执行状态，与MODEL_VERSION.STATUS分开；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelPublishStatus {
    /**
     * 正在读取配置、构建、校验和生成计划
     */
    PREPARING,
    /**
     * 正在执行或核验目标结构
     */
    EXECUTING,
    /**
     * 正在评估及执行安全补偿
     */
    COMPENSATING,
    /**
     * 整体核验及平台成功提交均已完成
     */
    SUCCEEDED,
    /**
     * 失败且已确认没有未处理物理效果
     */
    FAILED,
    /**
     * 失败且存在已确认残留效果
     */
    PARTIAL_FAILED,
    /**
     * 实际执行或提交效果暂时无法确认，必须先核验
     */
    UNKNOWN,
    /**
     * DDL全部完成，平台成功结构尚待提交
     */
    COMMIT_PENDING
}

