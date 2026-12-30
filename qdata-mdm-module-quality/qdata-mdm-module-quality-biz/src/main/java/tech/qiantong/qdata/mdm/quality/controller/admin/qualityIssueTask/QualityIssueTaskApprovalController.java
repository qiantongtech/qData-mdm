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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.core.domain.AjaxResult;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskApprovalDetailRespVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskApprovalPageReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskApprovalRecordRespVO;
import tech.qiantong.qdata.mdm.quality.service.qualityIssueTask.IQualityIssueTaskService;

import javax.validation.Valid;

/**
 * 整改任务审批 Controller
 *
 * @author qdata
 */
@Tag(name = "整改任务审批")
@Validated
@RestController
@RequestMapping("/quality/issueTask")
public class QualityIssueTaskApprovalController {
    private final IQualityIssueTaskService qualityIssueTaskService;

    public QualityIssueTaskApprovalController(IQualityIssueTaskService qualityIssueTaskService) {
        this.qualityIssueTaskService = qualityIssueTaskService;
    }

    @Operation(summary = "查看整改审批快照")
    @GetMapping("/{id}/approval-detail")
    public CommonResult<QualityIssueTaskApprovalDetailRespVO> approvalDetail(
            @PathVariable("id") Long id, @RequestParam("processInstanceId") String processInstanceId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "readOnly", defaultValue = "false") boolean readOnly) {
        return CommonResult.success(qualityIssueTaskService.getApprovalDetail(id, processInstanceId, taskId, readOnly));
    }

    /**
     * 按整改任务查询各次送审记录。列表查询权限与单次审批详情的查看权限分别判断。
     */
    @Operation(summary = "分页查询整改审批记录")
    @PreAuthorize("@ss.hasPermi('quality:issueTask:query')")
    @GetMapping("/{id}/approval-records")
    public CommonResult<PageResult<QualityIssueTaskApprovalRecordRespVO>> approvalRecords(
            @PathVariable("id") Long id, @Valid QualityIssueTaskApprovalPageReqVO page) {
        return CommonResult.success(qualityIssueTaskService.getApprovalRecords(id, page));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<AjaxResult> handleApprovalAccessDenied(AccessDeniedException error) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(AjaxResult.error(HttpStatus.FORBIDDEN, error.getMessage()));
    }
}
