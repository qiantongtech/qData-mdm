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

package tech.qiantong.qdata.mdm.system.api.flowMyBusiness.dto;

import lombok.*;

/**
 * 审批记录 DTO 对象 SYSTEM_FLOW_MY_BUSINESS
 *
 * @author qdata
 * @date 2025-04-25
 */
@Data
public class SystemFlowMyBusinessRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 流程定义key */
    private String processDefinitionKey;

    /** 流程定义id */
    private String processDefinitionId;

    /** 流程业务实例id */
    private String processInstanceId;

    /** 流程业务简要描述 */
    private String title;

    /** 业务表id */
    private Long dataId;

    /** 流程类型，0：服务资源，1：数据维护 */
    private String type;

    /** 业务类名，用来获取spring容器里的服务对象 */
    private String serviceImplName;

    /** 申请人 */
    private String proposer;

    /** 流程状态，0：审批中，1：审批中，2：审批通过，3：审批拒绝，4：审批撤回，5：审批异常 */
    private String actStatus;

    /** 当前节点在实例中的id */
    private String taskId;

    /** 当前节点名称 */
    private String taskName;

    /** 当前节点在流程定义中的id */
    private String taskNameId;

    /** 当前节点可以处理的用户名，String[]的json串 */
    private String todoUsers;

    /** 处理过的人，String[]的json串 */
    private String doneUsers;

    /** 当前节点优先级 */
    private String prority;

    /** 流程变量，是一个JsonObj类型 */
    private String flowValues;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    private Boolean delFlag;

}
