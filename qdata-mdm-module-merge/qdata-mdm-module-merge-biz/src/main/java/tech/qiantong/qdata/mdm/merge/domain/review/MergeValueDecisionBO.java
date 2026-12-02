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

package tech.qiantong.qdata.mdm.merge.domain.review;

import lombok.Data;

/**
 * 字段生存规则判定结果及其来源依据。
 *
 * @author chentangwen
 */
@Data
public class MergeValueDecisionBO {

    /** 是否存在无法唯一确定的字段冲突。 */
    private boolean conflict;

    /** 推荐值，无来源非空值时为空文本。 */
    private String value = "";

    /** 选定值的来源版本。 */
    private Long versionId;

    /** 决定该值的生存规则，没有命中时为空。 */
    private Long ruleId;
}
