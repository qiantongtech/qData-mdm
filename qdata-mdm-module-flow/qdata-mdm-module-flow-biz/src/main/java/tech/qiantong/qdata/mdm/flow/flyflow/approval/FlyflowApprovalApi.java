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

package tech.qiantong.qdata.mdm.flow.flyflow.approval;

import cc.flyflow.autoconfigure.FlyflowProperties;
import cc.flyflow.biz.bizprocess.BizFlowResolver;
import cc.flyflow.biz.bizprocess.BizProcessException;
import cc.flyflow.biz.bizprocess.BizProcessStartCmd;
import cc.flyflow.biz.bizprocess.FlyflowBizProcessApi;
import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IProcessInstanceCopyService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.common.constants.ApproveDescTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.vo.TaskCommentDto;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flowable.engine.HistoryService;
import org.flowable.engine.TaskService;
import org.flowable.engine.task.Comment;
import org.flowable.task.api.Task;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.common.core.domain.model.LoginUser;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.SecurityUtils;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalApi;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalSubmitSourceEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalSubmitReqDTO;
import tech.qiantong.qdata.mdm.flow.dal.dataobject.approval.ApprovalInstanceDO;
import tech.qiantong.qdata.mdm.flow.service.approval.ApprovalHandlerRegistry;
import tech.qiantong.qdata.mdm.flow.service.approval.IApprovalBindService;
import tech.qiantong.qdata.mdm.flow.service.approval.IApprovalInstanceService;
import tech.qiantong.qdata.mdm.system.service.ISysUserService;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * {@link ApprovalApi} 的 flyflow 实现：参数与异常在这里转换，业务模块感知不到 flyflow。
 * 发起人默认取当前登录用户（由 QDataFlyflowUserProvider 提供）。
 *
 * @author qdata
 */
@Service
public class FlyflowApprovalApi implements ApprovalApi {

    @Resource
    private FlyflowBizProcessApi bizProcessApi;
    @Resource
    private ISysUserService sysUserService;

    @Resource
    private ApprovalHandlerRegistry handlerRegistry;
    @Resource
    private IApprovalBindService approvalBindService;

    @Resource
    private BizFlowResolver flowResolver;
    @Resource
    private TaskService taskService;
    @Resource
    private HistoryService historyService;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private IApprovalInstanceService instanceService;
    @Resource
    private FlyflowProperties flyflowProperties;
    @Resource
    private IProcessInstanceRecordService processRecordService;
    @Resource
    private IProcessInstanceCopyService processCopyService;

    private static <T> T translate(Supplier<T> action) {
        try {
            return action.get();
        } catch (BizProcessException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApprovalRespDTO submit(ApprovalSubmitReqDTO req) {
        if (!handlerRegistry.contains(req.getBizType()) && !approvalBindService.isCustomBizType(req.getBizType())) {
            // 既没有处理器、也不是审批配置中维护的业务类型，提前拒绝
            throw new ServiceException("业务类型 [" + req.getBizType() + "] 未注册审批处理器，也未在审批配置中维护");
        }
        if (StrUtil.isBlank(flowResolver.resolveUniqueId(req.getBizType(), null))) {
            throw new ServiceException("“" + approvalBindService.getBizName(req.getBizType()) + "”未配置审批流程，请在“流程管理 - 审批配置”中绑定");
        }
        Authentication authentication = SecurityUtils.getAuthentication();
        Object principal = authentication == null ? null : authentication.getPrincipal();
        LoginUser user = principal instanceof LoginUser ? (LoginUser) principal : null;
        Long currentUserId = user == null ? null : user.getUserId();
        Long starterUserId = req.getStarterUserId() == null ? currentUserId : req.getStarterUserId();
        Map<String, Object> formData = req.getFormData() == null ? new HashMap<>() : new HashMap<>(req.getFormData());
        SysUser starter = starterUserId == null ? null : sysUserService.selectUserById(starterUserId);
        if (starter != null && starter.getDeptId() != null) {
            formData.put(ProcessInstanceConstant.VariableKey.START_USER_MAIN_DEPTID_KEY, starter.getDeptId().toString());
        }
        ApprovalRespDTO response = translate(() -> FlyflowApprovalConverter.toDTO(bizProcessApi.start(BizProcessStartCmd.builder()
                .bizType(req.getBizType())
                .bizId(req.getBizId())
                .starterUserId(starterUserId == null ? null : starterUserId.toString())
                .formData(formData)
                .build())));
        if (response == null || StrUtil.isBlank(response.getProcessInstanceId())) {
            throw new ServiceException("审批流程未返回实例编号");
        }
        String currentUserName = user == null || user.getUser() == null ? null : user.getUser().getNickName();
        ApprovalInstanceDO instance = new ApprovalInstanceDO();
        instance.setProcessInstanceId(response.getProcessInstanceId());
        instance.setBizType(req.getBizType());
        instance.setBizId(req.getBizId());
        ApprovalSubmitSourceEnum source = req.getSubmitSource() == null
                ? ApprovalSubmitSourceEnum.SYSTEM : req.getSubmitSource();
        instance.setSubmitSource(source.getCode());
        instance.setSubmitterId(starterUserId);
        instance.setSubmitterName(StrUtil.isBlank(req.getStarterName()) ? currentUserName : req.getStarterName());
        instance.setSubmitTime(LocalDateTime.now());
        instance.setCreatorId(currentUserId);
        instance.setCreateBy(currentUserName);
        instance.setCreateTime(new Date());
        instance.setValidFlag(true);
        instance.setDelFlag(false);
        // 登记业务标识和提交来源，供待办弹窗识别业务详情。
        instanceService.register(instance);
        return response;
    }

    @Override
    public boolean canHandleTask(String bizType, String bizId, String processInstanceId, String taskId) {
        return matchesSystemTask(bizType, bizId, processInstanceId, taskId)
                && isCurrentAssignee(processInstanceId, taskId, String.valueOf(SecurityUtils.getUserId()));
    }

    @Override
    public boolean canViewTask(String bizType, String bizId, String processInstanceId, String taskId) {
        if (!matchesSystemInstance(bizType, bizId, processInstanceId)) {
            return false;
        }
        String userId = String.valueOf(SecurityUtils.getUserId());
        if (StrUtil.isBlank(taskId)) {
            // 我的发起、抄送给我没有办理任务 ID；与列表使用相同的实例、租户和用户范围。
            String tenantId = resolveTaskTenantId();
            return processRecordService.lambdaQuery().eq(ProcessInstanceRecord::getTenantId, tenantId)
                    .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                    .eq(ProcessInstanceRecord::getUserId, userId).count() > 0
                    || processCopyService.lambdaQuery().eq(ProcessInstanceCopy::getTenantId, tenantId)
                    .eq(ProcessInstanceCopy::getProcessInstanceId, processInstanceId)
                    .eq(ProcessInstanceCopy::getUserId, userId).count() > 0;
        }
        return isCurrentAssignee(processInstanceId, taskId, userId)
                || historyService.createHistoricTaskInstanceQuery()
                .taskTenantId(resolveTaskTenantId()).processInstanceId(processInstanceId)
                .taskId(taskId).taskAssignee(userId).finished().count() > 0;
    }

    @Override
    public String findViewableTaskId(String bizType, String bizId, String processInstanceId) {
        if (!matchesSystemInstance(bizType, bizId, processInstanceId)) {
            return null;
        }
        String userId = String.valueOf(SecurityUtils.getUserId());
        String tenantId = resolveTaskTenantId();
        return taskService.createTaskQuery().taskTenantId(tenantId).processInstanceId(processInstanceId)
                .taskAssignee(userId).listPage(0, 1).stream().findFirst().map(task -> task.getId())
                .orElseGet(() -> historyService.createHistoricTaskInstanceQuery()
                        .taskTenantId(tenantId).processInstanceId(processInstanceId).taskAssignee(userId).finished()
                        .orderByHistoricTaskInstanceEndTime().desc().listPage(0, 1).stream()
                        .findFirst().map(task -> task.getId()).orElse(null));
    }

    private boolean matchesSystemTask(String bizType, String bizId, String processInstanceId, String taskId) {
        return StrUtil.isNotBlank(taskId) && matchesSystemInstance(bizType, bizId, processInstanceId);
    }

    /**
     * 校验流程实例确实由指定类型和编号的业务发起。
     */
    private boolean matchesSystemInstance(String bizType, String bizId, String processInstanceId) {
        if (StrUtil.isBlank(processInstanceId)) {
            return false;
        }
        ApprovalInstanceDO instance = instanceService.findByProcessInstanceId(processInstanceId);
        return instance != null && ApprovalSubmitSourceEnum.SYSTEM.getCode().equals(instance.getSubmitSource())
                && bizType.equals(instance.getBizType()) && bizId.equals(instance.getBizId());
    }

    private boolean isCurrentAssignee(String processInstanceId, String taskId, String userId) {
        return taskService.createTaskQuery().taskTenantId(resolveTaskTenantId()).processInstanceId(processInstanceId)
                .taskId(taskId).taskAssignee(userId).count() > 0;
    }

    private String resolveTaskTenantId() {
        // 业务详情接口不经过 Flyflow 的请求拦截器，沿用其配置的默认租户。
        return StrUtil.blankToDefault(TenantUtil.peek(), flyflowProperties.getDefaultTenantId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String bizType, String bizId, String reason) {
        translate(() -> {
            bizProcessApi.cancel(bizType, bizId, null, reason);
            return null;
        });
    }

    @Override
    public ApprovalRespDTO getLatest(String bizType, String bizId) {
        return bizProcessApi.getLatest(bizType, bizId).map(FlyflowApprovalConverter::toDTO).orElse(null);
    }

    @Override
    public Map<String, String> getSystemProcessInstanceIds(String bizType, Collection<String> bizIds) {
        return instanceService.findSystemProcessInstanceIds(bizType, bizIds);
    }

    /**
     * 批量查询当前租户的活动任务。会签任务按名称去重，并行节点按创建时间依次展示。
     *
     * @return 流程实例 ID 到节点名称的映射；没有有效节点名称的实例不返回
     */
    @Override
    public Map<String, String> getCurrentNodeNames(Collection<String> processInstanceIds) {
        if (processInstanceIds.isEmpty()) return Collections.emptyMap();
        List<Task> tasks = taskService.createTaskQuery().taskTenantId(resolveTaskTenantId())
                .processInstanceIdIn(processInstanceIds).active().orderByTaskCreateTime().asc().list();
        // 同一会签节点可能产生多条任务。按实例去重节点名，同时保留并行节点的创建顺序。
        Map<String, LinkedHashSet<String>> nodes = new HashMap<>();
        for (Task task : tasks) {
            if (StrUtil.isNotBlank(task.getName())) {
                nodes.computeIfAbsent(task.getProcessInstanceId(), id -> new LinkedHashSet<>()).add(task.getName());
            }
        }
        Map<String, String> result = new HashMap<>();
        nodes.forEach((id, names) -> result.put(id, String.join("、", names)));
        return result;
    }

    @Override
    public List<ApprovalRespDTO> listHistory(String bizType, String bizId) {
        return bizProcessApi.listHistory(bizType, bizId).stream()
                .map(FlyflowApprovalConverter::toDTO).collect(Collectors.toList());
    }

    @Override
    public String getRejectionReason(String processInstanceId) {
        return getLatestApprovalComment(processInstanceId, ApprovalStatusEnum.REJECTED);
    }

    @Override
    public String getLatestApprovalComment(String processInstanceId, ApprovalStatusEnum result) {
        if (StrUtil.isBlank(processInstanceId)
                || (result != ApprovalStatusEnum.APPROVED && result != ApprovalStatusEnum.REJECTED)) {
            return null;
        }
        ApproveDescTypeEnum type = result == ApprovalStatusEnum.APPROVED
                ? ApproveDescTypeEnum.PASS : ApproveDescTypeEnum.REFUSE;
        return taskService.getProcessInstanceComments(processInstanceId, type.getType())
                .stream()
                .max(Comparator.comparing(Comment::getTime).thenComparing(Comment::getId))
                .map(Comment::getFullMessage)
                .map(this::readCommentContent)
                .orElse(null);
    }

    private String readCommentContent(String message) {
        if (StrUtil.isBlank(message)) {
            return null;
        }
        try {
            TaskCommentDto comment = objectMapper.readValue(message, TaskCommentDto.class);
            return comment == null ? null : StrUtil.trimToNull(comment.getContent());
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    @Override
    public boolean retryNotify(Long approvalId) {
        return bizProcessApi.retryNotify(approvalId);
    }
}
