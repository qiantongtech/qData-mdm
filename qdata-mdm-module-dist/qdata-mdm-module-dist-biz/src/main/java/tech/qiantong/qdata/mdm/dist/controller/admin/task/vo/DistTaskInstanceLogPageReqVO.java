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
 * 分发任务执行日志 Request VO 对象 DIST_TASK_INSTANCE_LOG
 *
 * @author qdata
 * @date 2026-10-13
 */
@Schema(description = "分发任务执行日志 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DistTaskInstanceLogPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "分发任务运行实例ID", example = "")
    private Long instanceId;

    @Schema(description = "权威主数据记录ID", example = "")
    private Long masterRecordId;

    @Schema(description = "主数据编码快照", example = "")
    private String masterCode;

    @Schema(description = "主数据名称快照", example = "")
    private String masterName;

    @Schema(description = "分发状态：SUCCESS成功、FAILURE失败", example = "")
    private String distributeStatus;

    @Schema(description = "本条数据分发时间", example = "")
    private Date distributeTime;

    @Schema(description = "分发请求数据JSON", example = "")
    private String requestData;

    @Schema(description = "目标系统响应编码", example = "")
    private String responseCode;

    @Schema(description = "目标系统响应信息", example = "")
    private String responseMessage;

    @Schema(description = "失败原因", example = "")
    private String failReason;

    @Schema(description = "重试次数", example = "")
    private Long retryCount;




}
