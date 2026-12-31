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

package tech.qiantong.qdata.mdm.merge.approval;

import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.StringUtils;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalApi;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.master.service.data.reference.MasterReferenceService;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergeApprovalHistoryRespVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingApprovalDetailRespVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingDetailRespVO;
import tech.qiantong.qdata.mdm.merge.dal.mapper.manage.MergePendingMasterLogMapper;
import tech.qiantong.qdata.mdm.merge.service.manage.IMergeManageQueryService;

import javax.annotation.Resource;
import java.util.*;

import static tech.qiantong.qdata.mdm.merge.approval.MergeResultApprovalHandler.BIZ_TYPE;

/**
 * 合并结果和审批流程按提交实例关联，不能用当前合并状态推断历次审批状态。
 */
@Service
public class MergeApprovalHistoryService {
    @Resource
    private MergePendingMasterLogMapper logMapper;
    @Resource
    private ApprovalApi approvalApi;
    @Resource
    private IMergeManageQueryService queryService;
    @Resource
    private MasterReferenceService references;

    /**
     * 按送审日志顺序匹配工作流历史，每个有效实例只保留一行。查看权限单独计算，
     * 不可查看的记录不补充办理节点和驳回意见。
     */
    public List<MergeApprovalHistoryRespVO> records(Long pendingId) {
        List<MergeApprovalHistoryRespVO> submissions = logMapper.selectSubmissions(pendingId);
        if (submissions.isEmpty()) return submissions;
        String bizId = pendingId.toString();
        Map<String, ApprovalRespDTO> history = history(bizId);
        List<MergeApprovalHistoryRespVO> rows = new ArrayList<>();
        List<String> running = new ArrayList<>();
        for (MergeApprovalHistoryRespVO row : submissions) {
            String instance = row.getProcessInstanceId();
            // 提交日志已按时间倒序排列，同一实例只匹配最新一条，不重复展示。
            ApprovalRespDTO approval = history.remove(instance);
            if (approval == null) continue;
            row.setRequestNo(instance);
            row.setChangeType(BIZ_TYPE);
            row.setApprovalStatus(approval.getStatus().name());
            row.setFinishTime(approval.getEndTime());
            // 先保留送审摘要。下方的查看权限决定能否打开详情、查看当前节点和驳回意见。
            rows.add(row);
            // 发起人、抄送人可按实例查看；其余参与者只能用自己待办或办结的任务。
            if (!approvalApi.canViewTask(BIZ_TYPE, bizId, instance, null)) {
                row.setTaskId(approvalApi.findViewableTaskId(BIZ_TYPE, bizId, instance));
                if (StringUtils.isBlank(row.getTaskId())) continue;
            }
            row.setViewable(true);
            if (!approval.getStatus().isFinished()) running.add(instance);
            if (approval.getStatus() == ApprovalStatusEnum.REJECTED) {
                row.setOpinion(approvalApi.getRejectionReason(instance));
            }
        }
        Map<String, String> nodes = approvalApi.getCurrentNodeNames(running);
        for (MergeApprovalHistoryRespVO row : rows) {
            row.setCurrentNode(nodes.get(row.getProcessInstanceId()));
        }
        return rows;
    }

    /**
     * 按合并结果和流程实例读取本次提交快照，引用标签使用快照所对应的模型版本。
     *
     * @param pendingId 待合并结果 ID
     * @param instance 该结果某一次提交的流程实例 ID
     * @param taskId 当前用户的流程任务 ID
     * @param readOnly 为 true 时校验查看权限，否则要求任务可办理且流程尚未结束
     * @return 该次合并结果的送审快照，驳回时附带本次流程的驳回原因
     */
    public MergePendingApprovalDetailRespVO detail(Long pendingId, String instance, String taskId, boolean readOnly) {
        String bizId = pendingId.toString();
        boolean allowed = readOnly ? approvalApi.canViewTask(BIZ_TYPE, bizId, instance, taskId)
                : approvalApi.canHandleTask(BIZ_TYPE, bizId, instance, taskId);
        if (!allowed) throw new ServiceException("无权查看该合并审批任务", HttpStatus.FORBIDDEN);
        // 流程结束后仍可查看历史，但不能用已结束的实例继续办理。
        ApprovalRespDTO approval = history(bizId).get(instance);
        if (approval == null || (!readOnly && approval.getStatus().isFinished())) {
            throw new ServiceException("该合并审批任务已失效");
        }
        MergePendingDetailRespVO snapshot = queryService.approvalSnapshot(pendingId, instance, readOnly);
        if (approval.getStatus() == ApprovalStatusEnum.REJECTED) {
            snapshot.setRejectionReason(approvalApi.getRejectionReason(instance));
        }
        return MergePendingApprovalDetailRespVO.from(snapshot, instance,
                references.displayLabels(snapshot.getModelId(), snapshot.getModelVersionId()));
    }

    /**
     * 将指定合并结果的工作流历史按实例 ID 建索引。过滤业务归属不一致、编号为空或缺失状态的记录。
     */
    private Map<String, ApprovalRespDTO> history(String bizId) {
        Map<String, ApprovalRespDTO> result = new HashMap<>();
        for (ApprovalRespDTO approval : approvalApi.listHistory(BIZ_TYPE, bizId)) {
            if (BIZ_TYPE.equals(approval.getBizType()) && bizId.equals(approval.getBizId())
                    && StringUtils.isNotBlank(approval.getProcessInstanceId()) && approval.getStatus() != null) {
                result.put(approval.getProcessInstanceId(), approval);
            }
        }
        return result;
    }
}
