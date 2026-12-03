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

package tech.qiantong.qdata.mdm.master.controller.admin.source;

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
import tech.qiantong.qdata.mdm.master.controller.admin.source.vo.MasterSourceDetailRespVO;
import tech.qiantong.qdata.mdm.master.service.source.IMasterSourceRelService;

import javax.annotation.Resource;

/**
 * MASTER_SOURCE_REL 来源记录与 MASTER_FIELD_SOURCE_REL 当前版本字段来源的只读详情入口。
 */
@Tag(name = "主数据来源映射")
@RestController
@RequestMapping("/master/source/rel")
@Validated
public class MasterSourceRelController extends BaseController {

    @Resource
    private IMasterSourceRelService masterSourceRelService;

    /**
     * 查询主数据的有效来源记录及当前版本的字段取值来源。
     *
     * @param instanceId 可用模型实例 ID
     * @param masterDataId 权威主数据记录 ID
     * @return 全部有效来源记录及当前版本字段来源；无当前版本时字段来源为空列表
     */
    @Operation(summary = "查询单条主数据的来源记录与字段取值来源")
    @PreAuthorize("@ss.hasPermi('master:instance:source:list')")
    @GetMapping("/records/{instanceId}/{masterDataId}")
    public CommonResult<MasterSourceDetailRespVO> sourceDetail(
            @PathVariable Long instanceId, @PathVariable Long masterDataId) {
        return CommonResult.success(masterSourceRelService.getDetail(
                instanceId, masterDataId));
    }
}
