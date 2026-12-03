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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 分发任务 Request VO 对象 DIST_TASK
 *
 * @author qdata
 * @date 2026-10-13
 */
@Schema(description = "分发任务 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DistTaskPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分发任务名称", example = "")
    private String name;

    @Schema(description = "分发任务编码")
    private String code;

    @Schema(description = "目标系统名称")
    private String targetSystemName;

    @Schema(description = "目标系统ID；用于查询该系统关联的分发任务")
    private Long targetSystemId;

    @Schema(description = "主数据模型ID", example = "")
    private Long modelId;

    @Schema(description = "分发数据模式：FULL全量、INCREMENTAL增量", example = "")
    private String dataMode;

    @Schema(description = "执行方式：MANUAL人工执行、SCHEDULED定时执行", example = "")
    private String triggerType;

    @Schema(description = "任务状态：ENABLED启用、DISABLED停用")
    private String status;

    @Schema(description = "最近执行结果：RUNNING运行中、SUCCESS成功、FAILED失败")
    private String lastRunStatus;

}
