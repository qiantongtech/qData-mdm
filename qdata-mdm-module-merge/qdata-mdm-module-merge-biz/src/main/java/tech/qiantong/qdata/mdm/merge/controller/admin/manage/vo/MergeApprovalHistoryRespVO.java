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

package tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 每次合并结果送审一行，不包含结果数据和字段快照。
 */
@Data
public class MergeApprovalHistoryRespVO {
    /**
     * 本次送审的流程实例 ID，用于关联提交日志与工作流历史。
     */
    private String processInstanceId;
    /**
     * 申请编号：本次提交的流程实例 ID，与办理节点无关。
     */
    private String requestNo;
    /**
     * 当前用户可查看的任务 ID；允许直接按实例查看时无需提供。
     */
    private String taskId;
    /**
     * 当前用户是否有权打开该次送审的详情，不能通过申请编号推断权限。
     */
    private boolean viewable;
    /**
     * 审批业务类型，合并结果送审为 MERGE_RESULT_APPROVAL。
     */
    private String changeType;
    /**
     * 本次送审日志中的操作人 ID。
     */
    private String applicantId;
    /**
     * 本次送审日志记录的操作人名称。
     */
    private String applicantName;
    /**
     * 本次提交合并结果的时间，不是候选组创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;
    /**
     * 对应流程的结束时间，审批中为空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;
    /**
     * 当前用户可见的在审流程节点名称，多个名称以顿号分隔。
     */
    private String currentNode;
    /**
     * 本次流程的状态名称，独立于合并结果当前的处理状态。
     */
    private String approvalStatus;
    /**
     * 当前用户可见的本次驳回原因，非驳回记录为空。
     */
    private String opinion;
}
