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
import java.util.Date;
import java.util.List;
import lombok.Data;

/**
 * 检测范围；结束日期按当天 23:59:59.999 包含边界处理。
 *
 * @author chentangwen
 */
@Data
public class MergeDetectScopeBO {

    /** 是否限制待治理目标的来源系统与接收时间。 */
    private boolean custom;

    /** 指定来源系统编号，按输入顺序去重。 */
    private List<Long> systemIds = new ArrayList<>();

    /** 接收时间下限，包含边界。 */
    private Date start;

    /** 用户选择的结束日期，用于保存和展示。 */
    private Date end;

    /** 结束日期当天的最后一毫秒，用于实际筛选。 */
    private Date endInclusive;
}
