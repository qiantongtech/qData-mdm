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

package tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 审批配置新增/修改 Request VO
 *
 * @author qdata
 */
@Schema(description = "审批配置新增/修改 Request VO")
@Data
public class ApprovalConfigSaveReqVO {

    @Schema(description = "业务类型，新增后不可修改")
    @NotBlank(message = "业务类型不能为空")
    @Size(max = 64, message = "业务类型长度不能超过64个字符")
    @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "业务类型只能包含大写字母、数字和下划线，且以大写字母开头")
    private String bizType;

    @Schema(description = "业务名称，内置业务类型以审批处理器的名称为准")
    @Size(max = 64, message = "业务名称长度不能超过64个字符")
    private String bizName;

    @Schema(description = "流程唯一标识，为空表示暂不绑定")
    private String flowUniqueId;

    @Schema(description = "备注")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;
}
