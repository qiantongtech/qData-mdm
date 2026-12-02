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
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 按匹配关系的连通分量生成的候选组。
 *
 * @author chentangwen
 */
@Data
public class MergeMatchClusterBO {

    /** 成员在检测快照列表中的索引。 */
    private List<Integer> indexes = new ArrayList<>();

    /** 成员间命中的最佳匹配边。 */
    private List<MergeMatchEdgeBO> edges = new ArrayList<>();

    /** 组内最高匹配评分；单条组为 0。 */
    private BigDecimal maxScore = BigDecimal.ZERO;
}
