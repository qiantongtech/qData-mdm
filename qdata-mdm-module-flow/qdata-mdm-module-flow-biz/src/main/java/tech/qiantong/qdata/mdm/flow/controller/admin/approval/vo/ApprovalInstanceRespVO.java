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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批实例 Response VO
 *
 * @author qdata
 */
@Schema(description = "审批实例 Response VO")
@Data
public class ApprovalInstanceRespVO {

    @Schema(description = "流程实例 ID")
    private String processInstanceId;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "审批工作台的详情类型")
    private String detailType;

    @Schema(description = "业务记录 ID")
    private String bizId;

    @Schema(description = "提交来源（MANUAL 自主审批，SYSTEM 系统提交）")
    private String submitSource;

    @Schema(description = "提交人名称")
    private String submitterName;

    @Schema(description = "提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitTime;
}
