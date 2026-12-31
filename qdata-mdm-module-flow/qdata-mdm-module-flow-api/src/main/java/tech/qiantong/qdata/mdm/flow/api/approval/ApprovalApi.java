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

package tech.qiantong.qdata.mdm.flow.api.approval;

import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalSubmitReqDTO;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 业务审批门面：业务模块只依赖本接口（flow-api），不直接依赖工作流引擎。
 * <p>
 * 典型用法（用户操作后转审批）：
 * <pre>{@code
 * @Transactional(rollbackFor = Exception.class)
 * public void submit(Long id) {
 *     // 1. 业务单据置为审批中（带前置状态的条件更新，防并发重复提交）
 *     // 2. 发起审批，并把流程实例 id 记到业务单据上
 *     ApprovalRespDTO r = approvalApi.submit(ApprovalSubmitReqDTO.builder()
 *             .bizType(BIZ_TYPE).bizId(String.valueOf(id)).formData(form).build());
 * }
 * }</pre>
 * submit 加入调用方事务：业务回滚则审批一并回滚。审批结果由 {@link ApprovalHandler} 在事务提交后回调。
 * 业务校验失败（未绑定流程、重复提交等）抛 ServiceException。
 * <p>
 * 业务模块经本接口提交默认登记为系统提交。流程列表直接发起属于自主审批。
 *
 * @author qdata
 */
public interface ApprovalApi {

    /**
     * 判断当前用户是否为指定业务审批的当前待办处理人
     *
     * @param bizType           业务类型
     * @param bizId             业务记录 ID
     * @param processInstanceId 流程实例 ID
     * @param taskId            流程任务 ID
     * @return 当前用户是否有权办理
     */
    default boolean canHandleTask(String bizType, String bizId, String processInstanceId, String taskId) {
        return false;
    }

    /**
     * 判断当前用户能否查看指定任务；无任务 ID 时，仅按发起人或抄送人身份查看实例
     *
     * @param bizType           业务类型
     * @param bizId             业务记录 ID
     * @param processInstanceId 流程实例 ID
     * @param taskId            流程任务 ID
     * @return 当前用户是否有权查看
     */
    default boolean canViewTask(String bizType, String bizId, String processInstanceId, String taskId) {
        return canHandleTask(bizType, bizId, processInstanceId, taskId);
    }

    /**
     * 查找当前用户可查看的流程任务，优先返回其当前待办
     *
     * @param bizType           业务类型
     * @param bizId             业务记录 ID
     * @param processInstanceId 流程实例 ID
     * @return 可查看的流程任务 ID，无权限时返回 null
     */
    default String findViewableTaskId(String bizType, String bizId, String processInstanceId) {
        return null;
    }

    /**
     * 提交审批。同一业务已有审批中的流程时抛异常
     */
    ApprovalRespDTO submit(ApprovalSubmitReqDTO req);

    /**
     * 撤销该业务审批中的流程（没有则忽略），会回调 {@link ApprovalHandler#onCancelled}
     *
     * @param reason 撤销原因
     */
    void cancel(String bizType, String bizId, String reason);

    /**
     * 该业务最近一次审批，没有返回 null
     */
    ApprovalRespDTO getLatest(String bizType, String bizId);

    /**
     * 从公共登记中按业务单据查询最近一次系统提交的流程实例 ID。
     */
    Map<String, String> getSystemProcessInstanceIds(String bizType, Collection<String> bizIds);

    /**
     * 按流程实例批量查询当前租户的进行中节点名称，同一节点的会签任务只展示一次。实例集合为空时返回空映射。
     */
    Map<String, String> getCurrentNodeNames(Collection<String> processInstanceIds);

    default String getSystemProcessInstanceId(String bizType, String bizId) {
        return getSystemProcessInstanceIds(bizType, Collections.singletonList(bizId)).get(bizId);
    }

    /**
     * 该业务全部审批记录，按提交时间倒序
     */
    List<ApprovalRespDTO> listHistory(String bizType, String bizId);

    /**
     * 读取业务单据关联的指定流程实例的驳回意见。
     */
    String getRejectionReason(String processInstanceId);

    /** 按审批结果读取指定流程实例最后一次通过或驳回的意见。 */
    String getLatestApprovalComment(String processInstanceId, ApprovalStatusEnum result);

    /**
     * 回调失败（超过重试次数）后手动重推
     *
     * @return 是否已重新进入待回调
     */
    boolean retryNotify(Long approvalId);
}
