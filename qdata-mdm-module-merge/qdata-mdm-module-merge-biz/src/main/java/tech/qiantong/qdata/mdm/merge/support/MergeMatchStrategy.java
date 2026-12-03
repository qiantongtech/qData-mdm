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
import tech.qiantong.qdata.mdm.merge.domain.detect.MergeCompiledRuleBO;
import tech.qiantong.qdata.mdm.merge.domain.detect.MergeMatchEdgeBO;

/**
 * 一种完整匹配规则的执行策略。
 *
 * @author chentangwen
 */
public interface MergeMatchStrategy {

    /**
     * 比较两条记录，不满足当前策略命中条件时返回 {@code null}。
     * @param left 左侧记录，键为模型字段标识
     * @param right 右侧记录，键与左侧一致
     * @param rule 已通过配置校验的编译规则
     * @param registry 当前规则及字段算法使用的注册表
     * @return 命中分数和规则证据，未命中返回 null
     */
    MergeMatchEdgeBO match(Map<String, String> left, Map<String, String> right,
            MergeCompiledRuleBO rule, MergeMatchStrategyRegistry registry);
}
