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

package tech.qiantong.qdata.mdm.merge.domain.detect;

import lombok.Data;

/**
 * 单个匹配字段的编译配置。
 *
 * @author chentangwen
 */
@Data
public class MergeMatchFieldBO {

    /** 模型字段编码，兼容历史字段 ID。 */
    private String key;

    /** EXACT 精确匹配或 FUZZY 模糊匹配。 */
    private String method;

    /** 字段权重，必须为正数。 */
    private int weight;

    /** 模糊字段相似度阈值，范围为 0 至 100。 */
    private int threshold;
}
