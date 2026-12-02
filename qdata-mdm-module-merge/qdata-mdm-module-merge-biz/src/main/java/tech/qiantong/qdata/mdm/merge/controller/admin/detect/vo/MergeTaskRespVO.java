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

import java.util.Date;

/**
 * 重复检测任务
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
public class MergeTaskRespVO {
    private Long id;
    private String taskNo;
    private String taskName;
    private Long responsibleUserId;
    private String enableStatus;
    private String schedulerStatus;
    private String remark;
    private String triggerType;
    private String cronExpression;
    private Long modelId;
    private String scopeType;
    private String sourceSystemIds;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date receiveStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date receiveEndTime;
    private String scopeLabel;
    private String status;
    private Date lastExecuteTime;
    private Long lastExecuteDurationMillis;
    private String validFlag;
    /** 创建任务时保存的姓名。 */
    private String createBy;
    /** 创建任务的账号 ID，用于查询其联系电话。 */
    private Long creatorId;
    /** 创建账号登记的联系电话。 */
    private String createPhoneNumber;
    private Date createTime;
    private Long sourceCount;
    private Integer ruleCount;
    private Integer executeCount;
    private Long lastGroupCount;
}
