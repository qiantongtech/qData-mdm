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

package tech.qiantong.qdata.mdm.model.controller.admin.base.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * 模型审批列表仅返回申请摘要，审批快照由流程详情单独鉴权。
 */
@Data
public class ModelApprovalRecordRespVO {
    /**
     * 工作流实例 ID，与模型 ID 一起定位本次送审的快照。
     */
    private String processInstanceId;
    /**
     * 申请编号：本次提交的流程实例 ID。
     */
    private String requestNo;
    /**
     * 本次操作的业务类型：MODEL_UPDATE 修改、MODEL_PUBLISH 发布、MODEL_DISABLE 停用。
     */
    private String changeType;
    /**
     * 模型申请的处理结果。FAILED 表示流程已通过，但对应的模型操作未生效。
     */
    private String approvalStatus;
    /**
     * 申请人用户 ID，以字符串返回，供前端匹配用户信息。
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long applicantId;
    /**
     * 提交申请时记录的申请人名称。
     */
    private String applicantName;
    /**
     * 本次模型申请的登记时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;
    /**
     * 本次申请处理结束的时间，审批中为空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;
    /**
     * 审批中的办理节点名称；并行节点按任务创建顺序去重，以顿号分隔。
     */
    private String currentNode;
}
