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

package tech.qiantong.qdata.mdm.flow.service.approval;

import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalInstanceRespVO;
import tech.qiantong.qdata.mdm.flow.dal.dataobject.approval.ApprovalInstanceDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 审批实例登记与查询 Service
 *
 * @author qdata
 */
public interface IApprovalInstanceService {
    /**
     * 按流程实例 ID 幂等登记提交信息
     *
     * @param instance 审批实例登记信息
     */
    void register(ApprovalInstanceDO instance);

    /**
     * 查询审批实例登记记录
     *
     * @param processInstanceId 流程实例 ID
     * @return 审批实例记录，未登记时返回 null
     */
    ApprovalInstanceDO findByProcessInstanceId(String processInstanceId);

    /**
     * 查询审批实例展示信息
     *
     * @param processInstanceId 流程实例 ID
     * @return 审批实例展示信息，未登记时返回 null
     */
    ApprovalInstanceRespVO getApprovalInstance(String processInstanceId);

    /**
     * 批量查询审批实例展示信息
     *
     * @param processInstanceIds 流程实例 ID 列表
     * @return 已登记的审批实例展示信息
     */
    List<ApprovalInstanceRespVO> getApprovalInstances(List<String> processInstanceIds);

    /**
     * 查询同一业务历次审批实例，按提交时间和记录 ID 倒序排列
     *
     * @param bizType 业务类型
     * @param bizId 业务记录 ID
     * @return 审批实例登记记录
     */
    List<ApprovalInstanceDO> findByBusiness(String bizType, String bizId);

    /** 批量读取业务单据最近一次系统提交的有效登记。 */
    Map<String, String> findSystemProcessInstanceIds(String bizType, Collection<String> bizIds);
}
