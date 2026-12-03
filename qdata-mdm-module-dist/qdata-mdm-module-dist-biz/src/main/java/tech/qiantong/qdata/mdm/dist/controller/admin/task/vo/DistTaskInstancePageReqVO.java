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

package tech.qiantong.qdata.mdm.dist.controller.admin.task.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 分发任务执行实例 Request VO 对象 DIST_TASK_INSTANCE
 *
 * @author qdata
 * @date 2026-10-13
 */
@Schema(description = "分发任务执行实例 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DistTaskInstancePageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "分发任务ID", example = "")
    private Long taskId;

    @Schema(description = "运行批次号", example = "")
    private String batchNo;

    @Schema(description = "触发类型：MANUAL手动、SCHEDULED定时", example = "")
    private String triggerType;

    @Schema(description = "运行状态", example = "")
    private String runStatus;

    @Schema(description = "开始时间", example = "")
    private Date startTime;

    @Schema(description = "结束时间", example = "")
    private Date endTime;

    @Schema(description = "总记录数", example = "")
    private Long totalCount;

    @Schema(description = "成功记录数", example = "")
    private Long successCount;

    @Schema(description = "失败记录数", example = "")
    private Long failureCount;

    @Schema(description = "运行异常摘要", example = "")
    private String errorMessage;




}
