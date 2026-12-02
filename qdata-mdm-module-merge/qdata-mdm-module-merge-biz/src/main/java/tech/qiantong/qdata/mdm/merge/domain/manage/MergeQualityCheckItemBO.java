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

package tech.qiantong.qdata.mdm.merge.domain.manage;

import lombok.Data;

/**
 * 单项质量规则或模型约束的执行结果。
 *
 * @author chentangwen
 */
@Data
public class MergeQualityCheckItemBO {

    /**
     * 规则或模型约束名称。
     */
    private String ruleName;

    /**
     * 当前检测器是否支持并执行该规则。
     */
    private boolean executed;

    /**
     * 已执行的规则是否通过。
     */
    private boolean passed;

    /**
     * 单项执行说明。
     */
    private String message;
}
