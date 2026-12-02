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

package tech.qiantong.qdata.mdm.merge.support;

import java.util.Map;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.merge.domain.detect.MergeCompiledRuleBO;
import tech.qiantong.qdata.mdm.merge.domain.detect.MergeMatchEdgeBO;

/** 多字段加权策略，字段算法由同一注册表按 matchMethod 分派。 */
@Service("WEIGHTED")
public class MergeWeightedMatchStrategy implements MergeMatchStrategy {
    @Override
    public MergeMatchEdgeBO match(Map<String, String> left, Map<String, String> right,
            MergeCompiledRuleBO rule, MergeMatchStrategyRegistry registry) {
        return MergeMatchScoring.score(left, right, rule, (lv, rv, field, current) -> {
            String method = field.getMethod();
            if ("EXACT".equalsIgnoreCase(method)) {
                return MergeMatchScoring.exact(lv, rv);
            }
            if ("STD_EXACT".equalsIgnoreCase(method)) {
                return MergeMatchScoring.standardizedExact(lv, rv, current);
            }
            if ("FUZZY".equalsIgnoreCase(method)) {
                return MergeMatchScoring.fuzzy(lv, rv, field);
            }
            // 由注册表统一校验并抛出明确错误，避免未知算法静默降级。
            registry.get(method);
            return MergeMatchScoring.exact(lv, rv);
        });
    }
}
