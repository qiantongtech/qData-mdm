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
 * 发布过程阶段，对应实例进度及阶段日志；持久化及JSON使用枚举名称，不使用序号。
 */
public enum ModelPublishStage {
    /**
     * 读取并保存完整配置
     */
    READ_CONFIG,
    /**
     * 逻辑配置基础校验
     */
    CONFIG,
    /**
     * 构建完整来源及权威结构
     */
    BUILD,
    /**
     * 比较上次成功结构及本次结构
     */
    DIFF,
    /**
     * 校验变更边界
     */
    CHANGE,
    /**
     * 核验目标身份、实际结构及数据条件
     */
    TARGET,
    /**
     * 生成并保存完整执行计划
     */
    PLAN,
    /**
     * 顺序执行SQL
     */
    EXECUTE,
    /**
     * 核验真实执行结果
     */
    VERIFY,
    /**
     * 失败评估及安全补偿
     */
    COMPENSATE,
    /**
     * 平台短事务提交完整成功结构
     */
    COMMIT,
    /**
     * 关闭本次发布使用的自有资源
     */
    CLOSE
}

