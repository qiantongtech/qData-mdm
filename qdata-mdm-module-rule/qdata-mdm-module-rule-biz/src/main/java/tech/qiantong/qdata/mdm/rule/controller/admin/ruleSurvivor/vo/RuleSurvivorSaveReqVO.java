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
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

/**
 * 生存规则 创建/修改 Request VO RULE_SURVIVOR
 *
 * @author qdata
 * @date 2026-09-17
 */
@Schema(description = "生存规则 Response VO")
@Data
public class RuleSurvivorSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "负责人用户ID")
    private Long responsibleUserId;

    @JsonIgnore
    private boolean responsibleUserSpecified;

    @JsonSetter("responsibleUserId")
    public void setResponsibleUserId(Long responsibleUserId) {
        this.responsibleUserId = responsibleUserId;
        this.responsibleUserSpecified = true;
    }

    @Schema(description = "规则编码", example = "")
    @Size(max = 512, message = "规则编码长度不能超过512个字符")
    private String ruleCode;

    @Schema(description = "规则名称", example = "")
    @Size(max = 512, message = "规则名称长度不能超过512个字符")
    private String ruleName;

    @Schema(description = "主数据模型ID", example = "")
    private Long modelId;

    @Schema(description = "主数据模型版本号", example = "")
    @Size(max = 512, message = "主数据模型版本号长度不能超过512个字符")
    private String modelVersion;

    @Schema(description = "模型字段", example = "")
    @Size(max = 512, message = "模型字段长度不能超过512个字符")
    private String modelFieldId;

    @Schema(description = "配置异常标志;0正常，1配置异常", example = "")
    @Size(max = 512, message = "配置异常标志;0正常，1配置异常长度不能超过512个字符")
    private String abnormalFlag;

    @Schema(description = "生存策略", example = "")
    @Size(max = 512, message = "生存策略长度不能超过512个字符")
    private String ruleType;

    @Schema(description = "生存策略配置JSON字符串", example = "{\"sourcePriorityList\":[\"ERP\",\"SRM\",\"CRM\",\"WMS\"]}")
    @Size(max = 512, message = "生存策略配置JSON字符串长度不能超过512个字符")
    private String ruleConfig;

    @Schema(description = "规则启用状态;0无效停用，1有效启用", example = "")
    private Boolean validFlag;

    @Schema(description = "规则说明", example = "")
    @Size(max = 512, message = "规则说明长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
