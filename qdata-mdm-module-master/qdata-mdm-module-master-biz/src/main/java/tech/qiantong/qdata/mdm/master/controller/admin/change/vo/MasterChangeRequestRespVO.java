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

package tech.qiantong.qdata.mdm.master.controller.admin.change.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 直接维护审批申请单列表项。
 */
@Data
public class MasterChangeRequestRespVO {
    /**
     * 维护申请主键，用于查询申请明细，不是工作流实例 ID。
     */
    private String requestId;
    /**
     * 关联主数据 ID，按申请明细顺序去重并以字符串传输。
     */
    private List<String> masterDataIds;
    /**
     * 列表展示的申请编号，取工作流登记的流程实例 ID。
     */
    private String requestNo;
    /**
     * 本次维护申请的名称。
     */
    private String requestName;
    /**
     * 维护操作类型，如单条修改、批量导入或状态变更。
     */
    private String changeType;
    /**
     * 发起维护申请的用户名称。
     */
    private String applicantName;
    /**
     * 申请人用户 ID，按字符串返回，供记录详情页匹配联系方式。
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String applicantId;
    /**
     * 申请正式送审时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    /**
     * 申请处理结束时间。审批通过后仍需等待执行结果，不能用此字段代替审批通过时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;
    /**
     * 申请审批状态：0 审批中、1 已通过、2 已驳回、3 已撤回、4 已终止。
     */
    private String approvalStatus;
    /**
     * 写入正式主数据的执行状态：0 未执行、1 执行中、2 执行成功、3 部分成功、4 执行失败。
     */
    private String executeStatus;
    /**
     * 关联流程的实例 ID。优先使用工作流登记的编号，旧数据可回退到申请表的历史流程号。
     */
    private String flowInstanceId;
    /**
     * 正在办理本次申请的节点名称，已结束或未查到节点时省略。
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String currentNode;
    /**
     * 整张申请的明细总数，不限于当前主数据记录。
     */
    private Integer itemCount;
    /**
     * 根据当前申请的有效明细汇总的拟变更目标；无可靠明细时为“—”。
     */
    private String targetSummary;
}
