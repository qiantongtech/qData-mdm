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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.mdm.common.annotation.Log;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.enums.BusinessType;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalApi;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalBindReqVO;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalBizTypeRespVO;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalConfigSaveReqVO;
import tech.qiantong.qdata.mdm.flow.service.approval.ApprovalFlowCatalog;
import tech.qiantong.qdata.mdm.flow.service.approval.IApprovalBindService;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import java.util.List;

/**
 * 审批配置：维护业务类型及其绑定的审批流程。
 * 内置业务类型来自代码注册的审批处理器；自定义业务类型在页面上新增、修改、删除。
 *
 * @author qdata
 */
@Tag(name = "审批配置")
@RestController
@RequestMapping("/flow/approval/config")
@Validated
public class ApprovalConfigController extends BaseController {

    @Resource
    private IApprovalBindService approvalBindService;

    @Resource
    private ApprovalFlowCatalog flowCatalog;

    @Resource
    private ApprovalApi approvalApi;

    @Operation(summary = "业务类型及绑定情况")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:list')")
    @GetMapping("/bizTypes")
    public CommonResult<List<ApprovalBizTypeRespVO>> bizTypes() {
        return CommonResult.success(approvalBindService.listBizTypes());
    }

    @Operation(summary = "可绑定的审批流程")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:list')")
    @GetMapping("/flows")
    public CommonResult<List<ApprovalFlowCatalog.FlowOption>> flows() {
        return CommonResult.success(flowCatalog.listFlows());
    }

    @Operation(summary = "新增自定义业务类型")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:add')")
    @Log(title = "审批配置", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Boolean> add(@Valid @RequestBody ApprovalConfigSaveReqVO req) {
        approvalBindService.createConfig(req);
        return CommonResult.success(true);
    }

    @Operation(summary = "修改业务类型的审批配置")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:edit')")
    @Log(title = "审批配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Boolean> edit(@Valid @RequestBody ApprovalConfigSaveReqVO req) {
        approvalBindService.updateConfig(req);
        return CommonResult.success(true);
    }

    @Operation(summary = "删除审批配置")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:remove')")
    @Log(title = "审批配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Boolean> remove(@PathVariable @NotEmpty List<@Positive Long> ids) {
        approvalBindService.removeConfigs(ids);
        return CommonResult.success(true);
    }

    @Operation(summary = "绑定审批流程")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:edit')")
    @Log(title = "审批配置", businessType = BusinessType.UPDATE)
    @PutMapping("/bind")
    public CommonResult<Boolean> bind(@Valid @RequestBody ApprovalBindReqVO req) {
        approvalBindService.bind(req.getBizType(), req.getFlowUniqueId());
        return CommonResult.success(true);
    }

    @Operation(summary = "解除审批流程绑定")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:edit')")
    @Log(title = "审批配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/unbind")
    public CommonResult<Boolean> unbind(@RequestBody @NotEmpty List<@Positive Long> ids) {
        approvalBindService.unbind(ids);
        return CommonResult.success(true);
    }

    @Operation(summary = "重推失败的审批回调")
    @PreAuthorize("@ss.hasPermi('flow:approval:config:edit')")
    @Log(title = "审批配置", businessType = BusinessType.UPDATE)
    @PostMapping("/retryNotify/{approvalId}")
    public CommonResult<Boolean> retryNotify(@PathVariable Long approvalId) {
        return CommonResult.success(approvalApi.retryNotify(approvalId));
    }
}
