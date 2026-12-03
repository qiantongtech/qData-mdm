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

package tech.qiantong.qdata.mdm.ingest.controller.admin.ingest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.mdm.common.annotation.Log;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.enums.BusinessType;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataDetailRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataModelColumnRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataModelTreeRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataPageReqVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataPageRespVO;
import tech.qiantong.qdata.mdm.ingest.service.ingest.SourceDataService;

import javax.annotation.Resource;
import java.util.List;

/**
 * 来源数据接口。
 */
@Tag(name = "来源数据")
@RestController
@Validated
@RequestMapping("/ingest/source-data")
public class SourceDataController {

    @Resource
    private SourceDataService sourceDataService;

    @Operation(summary = "查询来源数据列表")
    @PreAuthorize("@ss.hasPermi('ingest:sourceData:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<SourceDataPageRespVO>> list(SourceDataPageReqVO pageReqVO) {
        return CommonResult.success(sourceDataService.getPage(pageReqVO));
    }

    @Operation(summary = "查询来源数据主数据模型树")
    @PreAuthorize("@ss.hasPermi('ingest:sourceData:list')")
    @GetMapping("/model-tree")
    public CommonResult<List<SourceDataModelTreeRespVO>> getModelTree() {
        return CommonResult.success(sourceDataService.getModelTree());
    }

    @Operation(summary = "查询来源数据页面的模型业务字段")
    @PreAuthorize("@ss.hasPermi('ingest:sourceData:list')")
    @GetMapping("/model/{modelId}/columns")
    public CommonResult<List<SourceDataModelColumnRespVO>> getModelColumns(@PathVariable Long modelId) {
        return CommonResult.success(sourceDataService.getModelColumns(modelId));
    }

    @Operation(summary = "查询来源数据详情")
    @PreAuthorize("@ss.hasPermi('ingest:sourceData:query')")
    @GetMapping("/{id}")
    public CommonResult<SourceDataDetailRespVO> getDetail(@PathVariable Long id, @RequestParam Long modelId) {
        return CommonResult.success(sourceDataService.getDetail(modelId, id));
    }

    @Operation(summary = "删除来源数据")
    @PreAuthorize("@ss.hasPermi('ingest:sourceData:remove')")
    @Log(title = "来源数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public CommonResult<Boolean> delete(@PathVariable Long id, @RequestParam Long modelId) {
        sourceDataService.deleteRecord(modelId, id);
        return CommonResult.success(Boolean.TRUE);
    }
}
