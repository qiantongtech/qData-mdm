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

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessGroup;
import cc.flyflow.biz.service.IProcessGroupService;
import cc.flyflow.biz.service.IProcessService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.flow.service.approval.ApprovalFlowCatalog;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 审批流程目录的 flyflow 实现：列出工作流里已发布且启用的流程
 *
 * @author qdata
 */
@Component
public class FlyflowApprovalFlowCatalog implements ApprovalFlowCatalog {

    @Resource
    private IProcessService processService;

    @Resource
    private IProcessGroupService processGroupService;

    @Value("${flyflow.default-tenant-id:1}")
    private String tenantId;

    @Override
    public List<FlowOption> listFlows() {
        List<Process> processes = processService.lambdaQuery()
                .eq(Process::getTenantId, tenantId)
                .eq(Process::getHidden, false)
                .eq(Process::getStop, false)
                .orderByAsc(Process::getGroupId).orderByAsc(Process::getSort)
                .list();
        Map<Long, String> groupNames = groupNames(processes.stream().map(Process::getGroupId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()));
        return processes.stream()
                .map(p -> new FlowOption(p.getUniqueId(), p.getName(), groupNames.get(p.getGroupId())))
                .collect(Collectors.toList());
    }

    @Override
    public FlowOption getFlow(String flowUniqueId) {
        if (StrUtil.isBlank(flowUniqueId)) {
            return null;
        }
        Process p = processService.lambdaQuery()
                .eq(Process::getTenantId, tenantId)
                .eq(Process::getUniqueId, flowUniqueId)
                .eq(Process::getHidden, false)
                .eq(Process::getStop, false)
                .one();
        if (p == null) {
            return null;
        }
        return new FlowOption(p.getUniqueId(), p.getName(),
                p.getGroupId() == null ? null : groupNames(Collections.singleton(p.getGroupId())).get(p.getGroupId()));
    }

    private Map<Long, String> groupNames(Set<Long> groupIds) {
        if (CollUtil.isEmpty(groupIds)) {
            return Collections.emptyMap();
        }
        return processGroupService.listByIds(groupIds).stream()
                .collect(Collectors.toMap(ProcessGroup::getId, ProcessGroup::getGroupName, (a, b) -> a));
    }
}
