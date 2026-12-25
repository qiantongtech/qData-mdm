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

package tech.qiantong.qdata.mdm.flow.api.approval.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;

import java.util.Date;

/**
 * 一次审批的快照：查询结果，也是审批结束回调的入参
 *
 * @author qdata
 */
@Data
public class ApprovalRespDTO {

    /**
     * 审批记录 id（雪花 id，按字符串输出避免前端精度丢失）。回调可能重复（至少一次），可用于幂等
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long approvalId;

    private String bizType;

    private String bizId;

    /**
     * 流程实例 id（可用于打开流程详情）
     */
    private String processInstanceId;

    private ApprovalStatusEnum status;

    private String starterUserId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 第几次回调（从 1 开始），仅回调时有意义
     */
    private Integer notifyAttempt;
}
