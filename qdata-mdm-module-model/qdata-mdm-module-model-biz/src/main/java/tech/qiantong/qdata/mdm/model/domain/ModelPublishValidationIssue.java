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

package tech.qiantong.qdata.mdm.model.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelValidationStage;

/**
 * 按顺序执行的校验规则（规则链）的单项错误，定位到阶段、规则及对象，不增加数据库ERROR_CODE。
 */
@Data
@NoArgsConstructor
public class ModelPublishValidationIssue {

    /**
     * CONFIG、CHANGE或TARGET
     */
    private ModelValidationStage stage;

    /**
     * 产生错误的规则名称
     */
    private String ruleName;

    /**
     * 模型/字段/索引的可读定位路径
     */
    private String objectPath;

    /**
     * 可以直接记录日志的错误原因
     */
    private String message;
}

