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

package tech.qiantong.qdata.mdm.model.base.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 同一成功模型版本、指定类别的规则信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ModelPublishedRulesRespDTO extends ModelPublishedRespDTO {
    /**
     * MATCH匹配、SURVIVOR生存、QUALITY质量，与具体策略ruleType区分。
     */
    private String ruleCategory;
    /**
     * 该主模型正常启用的规则，不混入子模型或其他模型的规则。
     */
    private List<ModelPublishedRuleRespDTO> rules = new ArrayList<>();
}
