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

package tech.qiantong.qdata.mdm.rule.api.rule.dto;

import lombok.Data;
import tech.qiantong.qdata.mdm.rule.api.ruleMatch.dto.RuleMatchRespDTO;
import tech.qiantong.qdata.mdm.rule.api.ruleSurvivor.dto.RuleSurvivorRespDTO;
import tech.qiantong.qdata.mdm.rule.api.ruleQuality.dto.RuleQualityRespDTO;
import java.util.ArrayList;
import java.util.List;

/** 模型发布需要保存的三类规则，复用规则模块现有DTO和完整配置文本。 */
@Data
public class RuleModelRulesRespDTO {
    /** 匹配规则，包含发布时的启停、逻辑删除标记。 */
    private List<RuleMatchRespDTO> match = new ArrayList<>();
    /** 生存规则，包含发布时的启停、逻辑删除标记。 */
    private List<RuleSurvivorRespDTO> survivor = new ArrayList<>();
    /** 质量规则，包含发布时的启停、逻辑删除标记。 */
    private List<RuleQualityRespDTO> quality = new ArrayList<>();
}
