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

package tech.qiantong.qdata.mdm.merge.controller.admin.manage;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.mdm.common.annotation.Log;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.enums.BusinessType;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.*;
import tech.qiantong.qdata.mdm.merge.service.manage.IMergeManageService;
import tech.qiantong.qdata.mdm.merge.approval.MergeApprovalHistoryService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 合并管理
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Tag(name = "合并管理")
@RestController
@RequestMapping("/merge/manage")
@Validated
public class MergeManageController extends BaseController {
    @Resource
    private IMergeManageService mergeManageService;

    @Resource
    private MergeApprovalHistoryService approvalHistoryService;

    @Operation(summary = "查询待提交结果")
    @PreAuthorize("@ss.hasPermi('merge:manage:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MergePendingRespVO>> list(MergePendingPageReqVO reqVO) {
        return CommonResult.success(mergeManageService.page(reqVO));
    }

    @Operation(summary = "查询待提交结果详情")
    @PreAuthorize("@ss.hasPermi('merge:manage:query')")
    @GetMapping("/{id}")
    public CommonResult<MergePendingDetailRespVO> get(@PathVariable("id") Long id) {
        return CommonResult.success(mergeManageService.detail(id));
    }

    /**
     * 读取指定送审实例的结果与来源对照。只读查看和办理分别按工作流权限校验。
     */
    @Operation(summary = "按审批任务读取合并审批内容")
    @GetMapping("/{id}/approval-detail")
    public CommonResult<MergePendingApprovalDetailRespVO> approvalDetail(
            @PathVariable("id") Long id, @RequestParam("processInstanceId") String processInstanceId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "readOnly", defaultValue = "false") boolean readOnly) {
        return CommonResult.success(approvalHistoryService.detail(id, processInstanceId, taskId, readOnly));
    }

    /**
     * 按送审次数返回审批历史，不包含调整、确认等普通操作日志。
     */
    @Operation(summary = "按提交实例查询合并审批历史")
    @PreAuthorize("@ss.hasPermi('merge:manage:query')")
    @GetMapping("/{id}/approval-history")
    public CommonResult<List<MergeApprovalHistoryRespVO>> approvalHistory(@PathVariable("id") Long id) {
        return CommonResult.success(approvalHistoryService.records(id));
    }

    /**
     * 分页查询当前结果的审批与流转记录。
     *
     * @param id    待合并结果编号
     * @param reqVO 分页参数
     * @return 审批与流转记录分页结果
     */
    @Operation(summary = "查询合并结果处理记录")
    @PreAuthorize("@ss.hasPermi('merge:manage:query')")
    @GetMapping("/{id}/approval-records")
    public CommonResult<PageResult<MergePendingApprovalRecordRespVO>> approvalRecords(
            @PathVariable("id") Long id, MergePendingLogPageReqVO reqVO) {
        return CommonResult.success(mergeManageService.approvalRecords(id, reqVO));
    }

    @Operation(summary = "调整字段")
    @PreAuthorize("@ss.hasPermi('merge:manage:adjust')")
    @Log(title = "合并管理", businessType = BusinessType.UPDATE)
    @PutMapping("/field")
    public CommonResult<Boolean> adjust(@Valid @RequestBody MergeFieldAdjustReqVO reqVO) {
        mergeManageService.adjust(reqVO, getUserId(), getNickName());
        return CommonResult.success(true);
    }

    @Operation(summary = "确认待提交结果")
    @PreAuthorize("@ss.hasPermi('merge:manage:confirm')")
    @Log(title = "合并管理", businessType = BusinessType.UPDATE)
    @PostMapping("/confirm")
    public CommonResult<Boolean> confirm(@Valid @RequestBody MergePendingActionReqVO reqVO) {
        mergeManageService.confirm(reqVO, getUserId(), getNickName());
        return CommonResult.success(true);
    }

    @Operation(summary = "重新执行质量检测")
    @PreAuthorize("@ss.hasPermi('merge:manage:quality')")
    @Log(title = "合并管理", businessType = BusinessType.UPDATE)
    @PostMapping("/quality")
    public CommonResult<Boolean> quality(@Valid @RequestBody MergePendingActionReqVO reqVO) {
        mergeManageService.recheck(reqVO, getUserId(), getNickName());
        return CommonResult.success(true);
    }

    @Operation(summary = "提交审批")
    @PreAuthorize("@ss.hasPermi('merge:manage:submit')")
    @Log(title = "合并管理", businessType = BusinessType.UPDATE)
    @PostMapping("/submit")
    public CommonResult<Boolean> submit(@Valid @RequestBody MergePendingActionReqVO reqVO) {
        mergeManageService.submit(reqVO, getUserId(), getNickName());
        return CommonResult.success(true);
    }

    @Operation(summary = "撤回审批")
    @PreAuthorize("@ss.hasPermi('merge:manage:submit')")
    @Log(title = "合并管理", businessType = BusinessType.UPDATE)
    @PostMapping("/withdraw")
    public CommonResult<Boolean> withdraw(@Valid @RequestBody MergePendingActionReqVO reqVO) {
        mergeManageService.withdraw(reqVO, getUserId(), getNickName());
        return CommonResult.success(true);
    }

    @Operation(summary = "取消审批")
    @PreAuthorize("@ss.hasPermi('merge:manage:submit')")
    @Log(title = "合并管理", businessType = BusinessType.UPDATE)
    @PostMapping("/cancel")
    public CommonResult<Boolean> cancel(@Valid @RequestBody MergePendingActionReqVO reqVO) {
        mergeManageService.cancel(reqVO, getUserId(), getNickName());
        return CommonResult.success(true);
    }

    @Operation(summary = "重新提交审批")
    @PreAuthorize("@ss.hasPermi('merge:manage:submit')")
    @Log(title = "合并管理", businessType = BusinessType.UPDATE)
    @PostMapping("/resubmit")
    public CommonResult<Boolean> resubmit(@Valid @RequestBody MergePendingActionReqVO reqVO) {
        mergeManageService.resubmit(reqVO, getUserId(), getNickName());
        return CommonResult.success(true);
    }
}
