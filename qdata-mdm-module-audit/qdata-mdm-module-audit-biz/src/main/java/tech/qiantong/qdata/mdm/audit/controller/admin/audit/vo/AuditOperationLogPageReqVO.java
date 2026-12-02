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

package tech.qiantong.qdata.mdm.audit.controller.admin.audit.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 业务操作审计 Request VO 对象 AUDIT_OPERATION_LOG
 *
 * @author qdata
 * @date 2026-09-22
 */
@Schema(description = "业务操作审计 Request VO")
@Data
public class AuditOperationLogPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "业务模块编码", example = "")
    private String moduleCode;

    @Schema(description = "功能编码", example = "")
    private String functionCode;

    @Schema(description = "业务对象类型", example = "")
    private String objectType;

    @Schema(description = "业务对象ID", example = "")
    private String objectId;

    @Schema(description = "业务对象名称", example = "")
    private String objectName;

    @Schema(description = "操作类型", example = "")
    private String type;

    @Schema(description = "操作人ID", example = "")
    private Long operatorId;

    @Schema(description = "操作人名称", example = "")
    private String operatorName;

    @Schema(description = "操作结果", example = "")
    private String operateResult;

    @Schema(description = "操作时间", example = "")
    private Date operateTime;

    @Schema(description = "请求IP", example = "")
    private String requestIp;

    @Schema(description = "请求ID", example = "")
    private String requestId;

    @Schema(description = "链路追踪ID", example = "")
    private String traceId;

    @Schema(description = "错误信息", example = "")
    private String errorMessage;




}

