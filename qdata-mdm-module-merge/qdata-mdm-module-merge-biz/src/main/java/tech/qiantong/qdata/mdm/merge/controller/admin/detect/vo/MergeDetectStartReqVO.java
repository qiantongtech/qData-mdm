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

package tech.qiantong.qdata.mdm.merge.controller.admin.detect.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 发起重复检测
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
public class MergeDetectStartReqVO {
    private String taskName;
    private Long responsibleUserId;
    private String enableStatus;
    private String remark;

    @NotNull(message = "主数据模型不能为空")
    private Long modelId;

    private String triggerType;
    private String cronExpression;

    /** 1全部待治理数据，2指定来源系统和接收时间 */
    private String scopeType;

    private List<Long> sourceSystemIds;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date receiveStartTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date receiveEndTime;

    /** 预览页码，仅用于重复检测范围预览。 */
    private Integer previewPage;

    /** 预览分页大小，仅用于重复检测范围预览。 */
    private Integer previewPageSize;
}
