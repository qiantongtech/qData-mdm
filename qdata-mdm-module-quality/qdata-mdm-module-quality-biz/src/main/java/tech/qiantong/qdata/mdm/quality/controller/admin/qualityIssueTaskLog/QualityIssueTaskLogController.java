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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskLog;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.mdm.common.annotation.Log;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.enums.BusinessType;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskLog.vo.QualityIssueTaskLogPageReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskLog.vo.QualityIssueTaskLogRespVO;
import tech.qiantong.qdata.mdm.quality.convert.qualityIssueTaskLog.QualityIssueTaskLogConvert;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskLog.QualityIssueTaskLogDO;
import tech.qiantong.qdata.mdm.quality.service.qualityIssueTaskLog.IQualityIssueTaskLogService;

import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * 问题整改记录日志Controller
 *
 * @author qdata
 * @date 2026-09-23
 */
@Tag(name = "问题整改记录日志")
@RestController
@RequestMapping("/quality/qualityIssueTaskLog")
@Validated
public class QualityIssueTaskLogController extends BaseController {
    @Resource
    private IQualityIssueTaskLogService qualityIssueTaskLogService;

    @Operation(summary = "查询问题整改记录日志列表")
    @PreAuthorize("@ss.hasPermi('quality:issueTask:query')")
    @GetMapping("/list")
    public CommonResult<PageResult<QualityIssueTaskLogRespVO>> list(@Valid QualityIssueTaskLogPageReqVO qualityIssueTaskLog) {
        PageResult<QualityIssueTaskLogDO> page = qualityIssueTaskLogService.getQualityIssueTaskLogPage(qualityIssueTaskLog);
        return CommonResult.success(BeanUtils.toBean(page, QualityIssueTaskLogRespVO.class));
    }

    @Operation(summary = "导出问题整改记录日志列表")
    @PreAuthorize("@ss.hasPermi('quality:issueTaskLog:export')")
    @Log(title = "问题整改记录日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, QualityIssueTaskLogPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<QualityIssueTaskLogDO> list = (List<QualityIssueTaskLogDO>) qualityIssueTaskLogService.getQualityIssueTaskLogPage(exportReqVO).getRows();
        ExcelUtil<QualityIssueTaskLogRespVO> util = new ExcelUtil<>(QualityIssueTaskLogRespVO.class);
        util.exportExcel(response, QualityIssueTaskLogConvert.INSTANCE.convertToRespVOList(list), "整改处理记录");
    }

    @Operation(summary = "获取问题整改记录日志详细信息")
    @PreAuthorize("@ss.hasPermi('quality:issueTask:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<QualityIssueTaskLogRespVO> getInfo(@PathVariable("id") Long id) {
        QualityIssueTaskLogDO qualityIssueTaskLogDO = qualityIssueTaskLogService.getQualityIssueTaskLogById(id);
        return CommonResult.success(BeanUtils.toBean(qualityIssueTaskLogDO, QualityIssueTaskLogRespVO.class));
    }

}
