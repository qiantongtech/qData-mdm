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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;

/**
 * 主数据质量任务执行实例 Response VO 对象 QUALITY_TASK_INSTANCE
 *
 * @author qdata
 * @date 2026-09-22
 */
@Schema(description = "主数据质量任务执行实例 Response VO")
@Data
public class QualityTaskInstanceRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "质量任务ID")
    @Schema(description = "质量任务ID", example = "")
    private Long qualityTaskId;

    @Excel(name = "质量任务编码")
    @Schema(description = "质量任务编码", example = "")
    private String taskCode;

    @Excel(name = "主数据模型ID")
    @Schema(description = "主数据模型ID", example = "")
    private Long modelId;

    @Excel(name = "主数据模型版本")
    @Schema(description = "主数据模型版本", example = "")
    private String modelVersion;

    @Excel(name = "实例编号")
    @Schema(description = "实例编号", example = "")
    private String executionNo;

    @Excel(name = "负责人ID")
    @Schema(description = "负责人ID", example = "")
    private String personCharge;

    @Excel(name = "负责人电话")
    @Schema(description = "负责人电话", example = "")
    private String contactNumber;

    @Excel(name = "触发方式：1人工执行、2定时执行")
    @Schema(description = "触发方式：1人工执行、2定时执行", example = "")
    private String triggerType;

    @Excel(name = "执行结果：1执行中、2失败、3部分成功、4成功")
    @Schema(description = "执行结果：1执行中、2失败、3部分成功、4成功", example = "")
    private String status;

    @Excel(name = "本次执行开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "本次执行开始时间", example = "")
    private Date startTime;

    @Excel(name = "本次执行结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "本次执行结束时间", example = "")
    private Date endTime;

    @Excel(name = "检查数据记录数")
    @Schema(description = "检查数据记录数", example = "")
    private Long totalCount;

    @Excel(name = "通过数据记录数")
    @Schema(description = "通过数据记录数", example = "")
    private Long passCount;

    @Excel(name = "问题数据记录数")
    @Schema(description = "问题数据记录数", example = "")
    private Long failCount;

    @Excel(name = "执行失败说明")
    @Schema(description = "执行失败说明", example = "")
    private String errorMessage;

    @Excel(name = "是否有效；0：无效，1：有效")
    @Schema(description = "是否有效；0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志：0未删除，1已删除")
    @Schema(description = "删除标志：0未删除，1已删除", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Excel(name = "创建人ID")
    @Schema(description = "创建人ID", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "最后更新人ID")
    @Schema(description = "最后更新人ID", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

}
