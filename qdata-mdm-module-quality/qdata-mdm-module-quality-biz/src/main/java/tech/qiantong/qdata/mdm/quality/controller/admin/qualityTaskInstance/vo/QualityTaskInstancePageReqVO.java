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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityTaskInstance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import java.util.Date;

/**
 * 主数据质量任务执行实例 Request VO 对象 QUALITY_TASK_INSTANCE
 *
 * @author qdata
 * @date 2026-09-22
 */
@Schema(description = "主数据质量任务执行实例 Request VO")
@Data
public class QualityTaskInstancePageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "质量任务ID", example = "")
    private Long qualityTaskId;

    @Schema(description = "质量任务编码", example = "")
    private String taskCode;

    @Schema(description = "主数据模型ID", example = "")
    private Long modelId;

    @Schema(description = "主数据模型版本", example = "")
    private String modelVersion;

    @Schema(description = "实例编号", example = "")
    private String executionNo;

    @Schema(description = "负责人ID", example = "")
    private String personCharge;

    @Schema(description = "负责人电话", example = "")
    private String contactNumber;

    @Schema(description = "触发方式：1人工执行、2定时执行", example = "")
    private String triggerType;

    @Schema(description = "执行结果：1执行中、2失败、3部分成功、4成功", example = "")
    private String status;

    @Schema(description = "本次执行开始时间", example = "")
    private Date startTime;

    @Schema(description = "本次执行结束时间", example = "")
    private Date endTime;

    @Schema(description = "检查数据记录数", example = "")
    private Long totalCount;

    @Schema(description = "通过数据记录数", example = "")
    private Long passCount;

    @Schema(description = "问题数据记录数", example = "")
    private Long failCount;

    @Schema(description = "执行失败说明", example = "")
    private String errorMessage;

    @Schema(description = "是否有效；0：无效，1：有效", example = "")
    private Boolean validFlag;


}
