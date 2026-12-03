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

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 聚类结果落库后的统计信息。
 *
 * @author chentangwen
 */
@Data
public class MergeDetectResultBO {

    /** 多成员候选组数量。 */
    private long groupCount;

    /** 单成员候选组数量。 */
    private long singleCount;

    /** 参与比较的历史来源记录数量。 */
    private long historyCount;

    /** 已纳入有效候选组的待治理来源编号。 */
    private List<Long> sourceIds = new ArrayList<>();
}
