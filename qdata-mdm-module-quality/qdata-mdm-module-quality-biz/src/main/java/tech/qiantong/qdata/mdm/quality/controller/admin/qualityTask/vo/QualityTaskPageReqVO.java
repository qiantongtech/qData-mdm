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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityTask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import java.util.Date;
import java.util.List;
import javax.validation.constraints.Positive;

/**
 * 主数据质量任务 Request VO 对象 QUALITY_TASK
 *
 * @author qdata
 * @date 2026-09-22
 */
@Schema(description = "主数据质量任务 Request VO")
@Data
public class QualityTaskPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "质量任务编码", example = "")
    private String taskCode;

    @Schema(description = "质量任务名称", example = "")
    private String taskName;

    @Schema(description = "负责人用户ID")
    @Positive(message = "负责人用户ID必须为正数")
    private Long responsibleUserId;

    @Schema(description = "主数据模型ID", example = "")
    private Long modelId;

    @Schema(description = "所选主数据域或目录下的模型ID集合")
    private List<Long> modelIds;

    @Schema(description = "主数据模型版本", example = "")
    private String modelVersion;

    @Schema(description = "数据范围类型：1全部权威主数据、2按条件筛选", example = "")
    private String dataScopeType;

    @Schema(description = "数据范围条件配置JSON", example = "")
    private String dataScopeConfig;

    @Schema(description = "是否启用定时执行：0否、1是", example = "")
    private String scheduleFlag;

    @Schema(description = "定时执行配置JSON", example = "")
    private String scheduleConfig;

    @Schema(description = "任务状态：1启用、2停用", example = "")
    private String status;

    @Schema(description = "最近一次实际启动执行的时间", example = "")
    private Date lastRunTime;

    @Schema(description = "最近一次运行状态：1执行中、2失败、3部分成功、4成功", example = "")
    private String lastRunStatus;

    @Schema(description = "是否有效；0：无效，1：有效", example = "")
    private Boolean validFlag;


}
