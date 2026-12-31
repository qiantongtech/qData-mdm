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

package tech.qiantong.qdata.mdm.master.approval;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.SecurityUtils;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalApi;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalSubmitSourceEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalSubmitReqDTO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestDO;
import tech.qiantong.qdata.mdm.master.dal.mapper.change.MasterChangeRequestMapper;
import tech.qiantong.qdata.mdm.master.service.change.IMasterExecuteTaskService;
import tech.qiantong.qdata.mdm.security.web.service.PermissionService;

import java.util.*;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class MasterChangeApprovalService {
    /**
     * 手工申请已保存但尚未送审，此时没有可用的流程实例 ID。
     */
    public static final String DRAFT_STATUS = "5";

    private final ApprovalApi approvalApi;
    private final MasterChangeRequestMapper requests;
    private final IMasterExecuteTaskService executeTasks;
    private final PermissionService permissionService;

    /**
     * 按审批业务类型和申请主键查询工作流登记的流程实例 ID。无需审批的操作返回 null。
     */
    public String getProcessInstanceId(MasterChangeApprovalType type, Long requestId) {
        return type == null ? null : approvalApi.getSystemProcessInstanceId(type.getBizType(), requestId.toString());
    }

    /**
     * 按流程实例批量查询在审节点，返回值以实例 ID 而非业务申请主键为键。
     */
    public Map<String, String> getCurrentNodeNames(Collection<String> processInstanceIds) {
        return approvalApi.getCurrentNodeNames(processInstanceIds);
    }

    /**
     * 只取指定实例的通过时间，避免重新送审后误用其他实例的结束时间。
     */
    public Date getApprovedTime(MasterChangeApprovalType type, Long requestId, String processInstanceId) {
        if (type == null || StringUtils.isBlank(processInstanceId)) return null;
        return approvalApi.listHistory(type.getBizType(), requestId.toString()).stream()
                .filter(approval -> processInstanceId.equals(approval.getProcessInstanceId())
                        && approval.getStatus() == ApprovalStatusEnum.APPROVED)
                .map(ApprovalRespDTO::getEndTime)
                .filter(Objects::nonNull)
                .findFirst().orElse(null);
    }

    /**
     * 按业务类型分组，每批最多查询 500 张申请的流程登记。
     *
     * @param <T> 申请列表或审批记录的行类型
     * @param rows 待补充流程实例 ID 的申请记录
     * @param changeType 从列表行提取维护操作类型
     * @param requestId 从列表行提取业务申请主键
     * @return 业务申请主键字符串到流程实例 ID 的映射
     */
    public <T> Map<String, String> getProcessInstanceIds(List<T> rows, Function<T, String> changeType,
                                                         Function<T, Long> requestId) {
        Map<MasterChangeApprovalType, List<String>> idsByType = new EnumMap<>(MasterChangeApprovalType.class);
        for (T row : rows) {
            MasterChangeApprovalType type = MasterChangeApprovalType.forChangeType(changeType.apply(row));
            if (type != null) idsByType.computeIfAbsent(type, key -> new ArrayList<>())
                    .add(requestId.apply(row).toString());
        }
        Map<String, String> result = new HashMap<>();
        idsByType.forEach((type, ids) -> {
            for (int start = 0; start < ids.size(); start += 500) {
                result.putAll(approvalApi.getSystemProcessInstanceIds(type.getBizType(),
                        ids.subList(start, Math.min(start + 500, ids.size()))));
            }
        });
        return result;
    }

    /**
     * 调用方在当前事务内保存待审批申请，工作流登记同一申请与流程的关联。
     */
    public String submit(MasterChangeApprovalType type, MasterChangeRequestDO request) {
        return submit(type, request, Collections.emptyMap());
    }

    public String submit(MasterChangeApprovalType type, MasterChangeRequestDO request, Map<String, Object> variables) {
        Map<String, Object> formData = new HashMap<>(variables);
        formData.put("requestNo", request.getRequestNo());
        formData.put("requestName", request.getRequestName());
        ApprovalRespDTO approval = approvalApi.submit(ApprovalSubmitReqDTO.builder()
                .bizType(type.getBizType())
                .bizId(request.getId().toString())
                .starterUserId(request.getApplicantId())
                .starterName(request.getApplicantName())
                .submitSource(ApprovalSubmitSourceEnum.SYSTEM)
                .formData(formData)
                .build());
        String processInstanceId = approval == null ? null : approval.getProcessInstanceId();
        if (StringUtils.isBlank(processInstanceId)) {
            throw new ServiceException("审批流程未返回实例编号");
        }
        return processInstanceId;
    }

    public void cancel(MasterChangeApprovalType type, Long requestId, String processInstanceId, String reason) {
        String bizId = requestId.toString();
        approvalApi.cancel(type.getBizType(), bizId, reason);
        ApprovalRespDTO latest = approvalApi.getLatest(type.getBizType(), bizId);
        if (latest == null || latest.getStatus() != ApprovalStatusEnum.CANCELLED
                || !Objects.equals(processInstanceId, latest.getProcessInstanceId())) {
            throw new ServiceException("审批流程已变化，请刷新申请状态", HttpStatus.WARN);
        }
    }

    /**
     * 先核对申请有效性及其绑定的流程实例，再按入口鉴权。
     * 只读入口允许有查看权限的任务参与人，或有查询权限的申请人本人；办理入口要求本人待办。
     */
    public void checkDetailAccess(MasterChangeRequestDO request, String processInstanceId, String taskId,
                                  boolean readOnly) {
        MasterChangeApprovalType type = request == null ? null
                : MasterChangeApprovalType.forRequest(request.getChangeType(), request.getChangeSource());
        // 先确认流程确实属于这张申请，避免把另一张申请的可见任务当作本次查看凭证。
        if (type == null || !Boolean.TRUE.equals(request.getValidFlag()) || Boolean.TRUE.equals(request.getDelFlag())
                || StringUtils.isBlank(processInstanceId)
                || !processInstanceId.equals(getProcessInstanceId(type, request.getId()))) {
            throw new AccessDeniedException("无权查看该主数据审批");
        }
        String bizId = request.getId().toString();
        String bizType = type.getBizType();
        // 申请人可凭本人申请的查询权限只读查看；实际办理仍须命中本人的待办任务。
        boolean allowed = readOnly
                ? (StringUtils.isNotBlank(taskId) && approvalApi.canViewTask(bizType, bizId, processInstanceId, taskId))
                || (Objects.equals(request.getApplicantId(), SecurityUtils.getUserId())
                && permissionService.hasPermi("master:change:query"))
                : StringUtils.isNotBlank(taskId) && approvalApi.canHandleTask(bizType, bizId, processInstanceId, taskId);
        if (!allowed) {
            throw new AccessDeniedException("无权查看该主数据审批");
        }
    }

    /**
     * 通过时在同一项目库事务内更新申请并建立执行任务。
     */
    @Transactional(rollbackFor = Exception.class)
    public void finish(MasterChangeApprovalType type, ApprovalRespDTO approval) {
        if (approval == null || !type.getBizType().equals(approval.getBizType()) || approval.getStatus() == null
                || !approval.getStatus().isFinished() || StringUtils.isBlank(approval.getProcessInstanceId())) {
            return;
        }
        Long requestId = Long.valueOf(approval.getBizId());
        if (!approval.getProcessInstanceId().equals(getProcessInstanceId(type, requestId))) {
            return;
        }
        LambdaUpdateWrapper<MasterChangeRequestDO> update = pendingRequest(type, requestId)
                .set(MasterChangeRequestDO::getUpdateTime, new Date());
        switch (approval.getStatus()) {
            case APPROVED:
                update.set(MasterChangeRequestDO::getStatus, "1")
                        .set(MasterChangeRequestDO::getRemark, "审批通过，等待写入正式主数据");
                break;
            case REJECTED:
                update.set(MasterChangeRequestDO::getStatus, "2")
                        .set(MasterChangeRequestDO::getTerminateReason, StringUtils.truncate(
                                approvalApi.getRejectionReason(approval.getProcessInstanceId()), 1024))
                        .set(MasterChangeRequestDO::getFinishTime, endTime(approval));
                break;
            case CANCELLED:
                update.set(MasterChangeRequestDO::getStatus, "3")
                        .set(MasterChangeRequestDO::getTerminateReason, "审批流程已撤回")
                        .set(MasterChangeRequestDO::getFinishTime, endTime(approval));
                break;
            default:
                return;
        }
        if (requests.update(null, update) == 1 && approval.getStatus() == ApprovalStatusEnum.APPROVED) {
            executeTasks.createPendingTask(requestId);
        }
    }

    /**
     * 只允许更新有效、未执行且仍在审批中的手工申请，避免重复通知再次生成执行任务。
     */
    private LambdaUpdateWrapper<MasterChangeRequestDO> pendingRequest(MasterChangeApprovalType type, Long requestId) {
        return new LambdaUpdateWrapper<MasterChangeRequestDO>()
                .eq(MasterChangeRequestDO::getId, requestId)
                .eq(MasterChangeRequestDO::getChangeType, type.getChangeType())
                .eq(MasterChangeRequestDO::getChangeSource, "MANUAL")
                .eq(MasterChangeRequestDO::getStatus, "0")
                .eq(MasterChangeRequestDO::getExecuteStatus, "0")
                .eq(MasterChangeRequestDO::getValidFlag, true)
                .eq(MasterChangeRequestDO::getDelFlag, false);
    }

    /**
     * 优先使用流程实际结束时间；通知未携带时间时使用本次处理时间。
     */
    private Date endTime(ApprovalRespDTO approval) {
        return approval.getEndTime() == null ? new Date() : approval.getEndTime();
    }
}
