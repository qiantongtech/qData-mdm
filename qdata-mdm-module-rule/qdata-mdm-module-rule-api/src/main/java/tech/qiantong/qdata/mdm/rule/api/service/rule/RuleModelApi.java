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

package tech.qiantong.qdata.mdm.rule.api.service.rule;

import tech.qiantong.qdata.mdm.rule.api.rule.dto.RuleModelRulesRespDTO;
import java.util.Collection;

/** 规则模块向模型发布提供关联规则读取，调用方不直接访问规则表。 */
public interface RuleModelApi {
    /**
     * 按规则表MODEL_ID读取指定主模型及子模型的三类规则。
     * 完整保留规则配置、字段关联及状态，供发布时保存；不表示这些规则均可直接执行。
     *
     * @param modelIds 需要读取的模型ID集合，不得为空；重复ID会去重
     * @return 三类规则列表，无关联记录时对应列表为空，读取失败则抛出异常
     */
    RuleModelRulesRespDTO getModelRules(Collection<Long> modelIds);
}
