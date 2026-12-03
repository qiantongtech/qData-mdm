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

package tech.qiantong.qdata.mdm.rule.controller.admin.ruleSurvivor.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 生存规则 Request VO 对象 RULE_SURVIVOR
 *
 * @author qdata
 * @date 2026-09-17
 */
@Schema(description = "生存规则 Request VO")
@Data
public class RuleSurvivorPageReqVO extends PageParam {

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

    @Schema(description = "模型字段", example = "")
    private String modelFieldId;

    @Schema(description = "配置异常标志;0正常，1配置异常", example = "")
    private String abnormalFlag;

    @Schema(description = "生存策略", example = "")
    private String ruleType;

    @Schema(description = "生存策略配置JSON字符串", example = "")
    private String ruleConfig;

    @Schema(description = "规则启用状态;0无效停用，1有效启用", example = "")
    private Boolean validFlag;

    @Schema(description = "规则说明", example = "")
    private String description;



}
