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

package tech.qiantong.qdata.mdm.rule.controller.admin.ruleMatch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 匹配规则 Request VO 对象 RULE_MATCH
 *
 * @author qdata
 * @date 2026-09-15
 */
@Schema(description = "匹配规则 Request VO")
@Data
public class RuleMatchPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "规则编码", example = "")
    private String ruleCode;

    @Schema(description = "规则名称", example = "")
    private String ruleName;

    @Schema(description = "主数据模型ID", example = "")
    private Long modelId;

    @Schema(description = "主数据模型版本号", example = "")
    private String modelVersion;

    @Schema(description = "优先级", example = "")
    private Long priority;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "配置异常标志", example = "")
    private String abnormalFlag;

    @Schema(description = "模型字段ID", example = "")
    private String modelFieldId;

    @Schema(description = "规则类型", example = "")
    private String ruleType;

    @Schema(description = "匹配参数", example = "")
    private String ruleConfig;

    @Schema(description = "匹配分值", example = "")
    private Long ruleScore;

    @Schema(description = "描述", example = "")
    private String description;



}
