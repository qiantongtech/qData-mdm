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

import java.util.Date;

/**
 * 业务类型及其审批流程绑定
 *
 * @author qdata
 */
@Schema(description = "审批配置 Response VO")
@Data
public class ApprovalBizTypeRespVO {

    @Schema(description = "审批配置记录 ID，内置业务类型未配置时为空")
    private String id;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务名称")
    private String bizName;

    @Schema(description = "绑定的流程唯一标识")
    private String flowUniqueId;

    @Schema(description = "绑定的流程名称")
    private String flowName;

    @Schema(description = "绑定的流程当前是否可用（未停用、未删除）")
    private Boolean flowAvailable;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "是否内置业务类型（代码注册了审批处理器，业务类型和名称不可修改）")
    private Boolean builtIn;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新时间")
    private Date updateTime;
}
