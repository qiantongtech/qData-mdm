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

import java.math.BigDecimal;
import lombok.Data;

/**
 * 两条记录之间选出的最佳匹配。
 *
 * @author chentangwen
 */
@Data
public class MergeMatchEdgeBO {

    /** 左记录在检测快照列表中的索引。 */
    private int left;

    /** 右记录在检测快照列表中的索引。 */
    private int right;

    /** 最佳匹配规则编号。 */
    private Long ruleId;

    /** 0 至 100 的综合评分，以两位小数保存。 */
    private BigDecimal score = BigDecimal.ZERO;

    /** 命中字段列表 JSON。 */
    private String matchFields;

    /** 命中规则与评分说明。 */
    private String reason;

    /** 最佳规则配置快照。 */
    private String snapshot;
}
