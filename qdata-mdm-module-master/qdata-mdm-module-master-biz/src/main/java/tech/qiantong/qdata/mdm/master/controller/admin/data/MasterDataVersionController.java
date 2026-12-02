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

package tech.qiantong.qdata.mdm.master.controller.admin.data;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterDataVersionPageReqVO;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterDataVersionRespVO;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterDataVersionSnapshotRespVO;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataVersionService;

import javax.annotation.Resource;

/**
 * MASTER_DATA_VERSION 历史版本列表与快照只读入口；不提供版本维护或导入导出。
 */
@Tag(name = "主数据版本")
@RestController
@RequestMapping("/master/data/version")
@Validated
public class MasterDataVersionController extends BaseController {

    @Resource
    private IMasterDataVersionService masterDataVersionService;

    @Operation(summary = "查询单条主数据的正式数据版本记录")
    @PreAuthorize("@ss.hasPermi('master:instance:version:list')")
    @GetMapping("/list/{instanceId}/{masterDataId}")
    public CommonResult<PageResult<MasterDataVersionRespVO>> list(
            @PathVariable Long instanceId, @PathVariable Long masterDataId,
            MasterDataVersionPageReqVO reqVO) {
        return CommonResult.success(masterDataVersionService.getPage(
                instanceId, masterDataId, reqVO));
    }

    @Operation(summary = "查询单条主数据的历史版本快照")
    @PreAuthorize("@ss.hasPermi('master:instance:version:list')")
    @GetMapping("/snapshot/{instanceId}/{masterDataId}/{versionId}")
    public CommonResult<MasterDataVersionSnapshotRespVO> snapshot(
            @PathVariable Long instanceId, @PathVariable Long masterDataId,
            @PathVariable Long versionId) {
        return CommonResult.success(masterDataVersionService.getSnapshot(instanceId, masterDataId, versionId));
    }
}
