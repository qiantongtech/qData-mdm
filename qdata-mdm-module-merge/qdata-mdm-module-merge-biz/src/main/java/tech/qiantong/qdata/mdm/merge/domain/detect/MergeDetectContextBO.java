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

import java.util.List;
import lombok.Data;
import tech.qiantong.qdata.mdm.merge.support.SourceSnapshot;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelBaseDO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelColumnDO;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleMatch.RuleMatchDO;

/**
 * 本次检测固定的模型、规则、范围和来源快照。
 *
 * @author chentangwen
 */
@Data
public class MergeDetectContextBO {

    /** 已发布的模型及版本。 */
    private ModelBaseDO model;

    /** 模型字段。 */
    private List<ModelColumnDO> columns;

    /** 可执行匹配规则，顺序决定同分时优先选择的规则。 */
    private List<RuleMatchDO> rules;

    /** 已校验的检测范围。 */
    private MergeDetectScopeBO scope;

    /** 目标和历史比较数据的固定快照。 */
    private List<SourceSnapshot> snapshots;

    /** 无法构成有效快照的记录数量。 */
    private int skippedCount;

    /** 可参与本次检测的待治理目标数量。 */
    private int targetCount;
}
