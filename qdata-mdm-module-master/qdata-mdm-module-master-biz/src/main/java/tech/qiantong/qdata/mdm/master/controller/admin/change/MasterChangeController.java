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

package tech.qiantong.qdata.mdm.master.controller.admin.change;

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
import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangePageReqVO;
import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangeRespVO;
import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangeSnapshotRespVO;
import tech.qiantong.qdata.mdm.master.service.change.IMasterChangeService;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * MASTER_CHANGE 已生效业务变更历史的只读入口；不提供维护或导入导出。
 */
@Tag(name = "主数据变更历史")
@RestController
@RequestMapping("/master/change")
@Validated
public class MasterChangeController extends BaseController {

    @Resource
    private IMasterChangeService masterChangeService;

    @Operation(summary = "查询单条主数据已生效的业务变更记录")
    @PreAuthorize("@ss.hasPermi('master:instance:change:list')")
    @GetMapping("/list/{instanceId}/{masterDataId}")
    public CommonResult<PageResult<MasterChangeRespVO>> list(
            @PathVariable Long instanceId, @PathVariable Long masterDataId,
            @Valid MasterChangePageReqVO reqVO) {
        return CommonResult.success(masterChangeService.getPage(instanceId, masterDataId, reqVO));
    }

    @Operation(summary = "查询单条主数据已生效变更的前后快照")
    @PreAuthorize("@ss.hasPermi('master:instance:change:list')")
    @GetMapping("/snapshot/{instanceId}/{masterDataId}/{changeId}")
    public CommonResult<MasterChangeSnapshotRespVO> snapshot(
            @PathVariable Long instanceId, @PathVariable Long masterDataId,
            @PathVariable Long changeId) {
        return CommonResult.success(
                masterChangeService.getSnapshot(instanceId, masterDataId, changeId));
    }
}
