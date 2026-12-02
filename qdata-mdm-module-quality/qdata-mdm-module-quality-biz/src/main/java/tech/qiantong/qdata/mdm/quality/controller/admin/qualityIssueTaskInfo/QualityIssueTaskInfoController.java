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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskInfo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskInfo.vo.QualityIssueTaskInfoRespVO;
import tech.qiantong.qdata.mdm.quality.convert.qualityIssueTaskInfo.QualityIssueTaskInfoConvert;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskInfo.QualityIssueTaskInfoDO;
import tech.qiantong.qdata.mdm.quality.service.qualityIssueTaskInfo.IQualityIssueTaskInfoService;

import java.util.List;
import javax.annotation.Resource;

/**
 * 查询整改任务明细。明细由整改流程写入。
 */
@Tag(name = "质量问题整改任务明细")
@RestController
@RequestMapping("/quality/qualityIssueTaskInfo")
@Validated
public class QualityIssueTaskInfoController extends BaseController {
    @Resource
    private IQualityIssueTaskInfoService qualityIssueTaskInfoService;

    @Operation(summary = "查询整改任务的问题项明细列表")
    @PreAuthorize("@ss.hasPermi('quality:issueTask:query')")
    @GetMapping("/list")
    public CommonResult<List<QualityIssueTaskInfoRespVO>> list(@RequestParam("taskId") Long taskId) {
        List<QualityIssueTaskInfoDO> list = qualityIssueTaskInfoService.listByTaskId(taskId);
        return CommonResult.success(QualityIssueTaskInfoConvert.INSTANCE.convertToRespVOList(list));
    }

    @Operation(summary = "获取问题项明细详情")
    @PreAuthorize("@ss.hasPermi('quality:issueTask:query')")
    @GetMapping("/{id}")
    public CommonResult<QualityIssueTaskInfoRespVO> getInfo(@PathVariable("id") Long id) {
        QualityIssueTaskInfoDO detail = qualityIssueTaskInfoService.getById(id);
        return CommonResult.success(QualityIssueTaskInfoConvert.INSTANCE.convertToRespVO(detail));
    }

}
