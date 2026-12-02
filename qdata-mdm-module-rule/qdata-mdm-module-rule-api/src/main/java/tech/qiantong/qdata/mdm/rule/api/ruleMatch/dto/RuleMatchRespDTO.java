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

package tech.qiantong.qdata.mdm.rule.api.ruleMatch.dto;

import lombok.*;

/**
 * 匹配规则 DTO 对象 RULE_MATCH
 *
 * @author qdata
 * @date 2026-09-15
 */
@Data
public class RuleMatchRespDTO {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 规则编码 */
    private String ruleCode;

    /** 规则名称 */
    private String ruleName;

    /** 主数据模型ID */
    private Long modelId;

    /** 主数据模型版本号 */
    private String modelVersion;

    /** 优先级 */
    private Long priority;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 配置异常标志 */
    private String abnormalFlag;

    /** 模型字段ID */
    private String modelFieldId;

    /** 规则类型 */
    private String ruleType;

    /** 匹配参数 */
    private String ruleConfig;

    /** 匹配分值 */
    private Long ruleScore;

    /** 描述 */
    private String description;

    /** 删除标志;1：已删除，0：未删除 */
    private Boolean delFlag;


}
