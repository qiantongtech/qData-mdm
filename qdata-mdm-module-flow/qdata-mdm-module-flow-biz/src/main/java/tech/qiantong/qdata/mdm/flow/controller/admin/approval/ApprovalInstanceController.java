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

package tech.qiantong.qdata.mdm.flow.controller.admin.approval;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalInstanceBatchReqVO;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalInstanceRespVO;
import tech.qiantong.qdata.mdm.flow.service.approval.IApprovalInstanceService;

import javax.annotation.Resource;
import java.util.List;

/**
 * 审批实例登记信息查询
 *
 * @author qdata
 */
@Tag(name = "审批实例")
@RestController
@RequestMapping("/flow/approval/instance")
public class ApprovalInstanceController {
    @Resource
    private IApprovalInstanceService instanceService;

    @Operation(summary = "批量查询审批实例")
    @PostMapping("/batch")
    public CommonResult<List<ApprovalInstanceRespVO>> batch(@RequestBody(required = false) ApprovalInstanceBatchReqVO request) {
        return CommonResult.success(instanceService.getApprovalInstances(request == null ? null : request.getProcessInstanceIds()));
    }

    @Operation(summary = "查询审批实例")
    @GetMapping("/{processInstanceId}")
    public CommonResult<ApprovalInstanceRespVO> get(@PathVariable("processInstanceId") String processInstanceId) {
        return CommonResult.success(instanceService.getApprovalInstance(processInstanceId));
    }
}
