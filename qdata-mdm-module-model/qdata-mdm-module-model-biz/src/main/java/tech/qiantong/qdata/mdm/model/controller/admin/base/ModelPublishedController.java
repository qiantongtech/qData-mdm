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

package tech.qiantong.qdata.mdm.model.controller.admin.base;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.*;
import tech.qiantong.qdata.mdm.model.service.base.impl.ModelPublishedQueryService;

import javax.annotation.Resource;
import java.util.List;

/**
 * 已发布模型公共查询，不增加发布操作入口。
 */
@Tag(name = "已发布模型查询")
@RestController
@RequestMapping("/model/published")
@Validated
public class ModelPublishedController extends BaseController {

    /** 读取成功发布的模型、字段、规则和物化信息。 */
    @Resource
    private ModelPublishedQueryService publishedQueryService;

    /**
     * 按成功模型内容筛选，返回基本信息和发布版本，不附带字段或物化信息。
     */
    @Operation(summary = "查询已发布模型列表")
    @PreAuthorize("@ss.hasPermi('model:base:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<ModelPublishedRespVO>> list(ModelPublishedPageReqVO request) {
        return CommonResult.success(BeanUtils.toBean(publishedQueryService.getPublishedModelPage(request), ModelPublishedRespVO.class));
    }

    @Operation(summary = "查询已发布模型树")
    @PreAuthorize("@ss.hasPermi('model:base:list')")
    @GetMapping("/tree")
    public CommonResult<List<ModelTreeRespVO>> tree() {
        return CommonResult.success(publishedQueryService.getPublishedModelTree());
    }

    /**
     * 模型正在修订或发布失败时，仍返回最近一次成功发布的信息。
     */
    @Operation(summary = "查询已发布模型基础信息")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping("/{id}")
    public CommonResult<ModelPublishedRespVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(BeanUtils.toBean(publishedQueryService.getPublishedModel(id), ModelPublishedRespVO.class));
    }

    /**
     * 一次返回成功版本的主子字段和引用信息，避免调用方拼接不同版本配置。
     */
    @Operation(summary = "查询已发布模型字段及子模型")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping("/{id}/structure")
    public CommonResult<ModelPublishedStructureRespVO> getStructure(@PathVariable("id") Long id) {
        return CommonResult.success(BeanUtils.toBean(publishedQueryService.getPublishedModelStructure(id), ModelPublishedStructureRespVO.class));
    }

    /**
     * 返回成功实例保存的物化信息，不触发建表或业务库探查。
     */
    @Operation(summary = "查询已发布模型物化信息")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping("/{id}/materialization")
    public CommonResult<ModelPublishedMaterializationRespVO> getMaterialization(@PathVariable("id") Long id) {
        return CommonResult.success(BeanUtils.toBean(publishedQueryService.getPublishedModelMaterialization(id), ModelPublishedMaterializationRespVO.class));
    }

    /**
     * ruleCategory选择三类规则，具体策略仍在返回的ruleType中。
     */
    @Operation(summary = "查询已发布模型关联规则")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping("/{id}/rules")
    public CommonResult<ModelPublishedRulesRespVO> getRules(@PathVariable("id") Long id,
                                                            @RequestParam("ruleCategory") String ruleCategory) {
        return CommonResult.success(BeanUtils.toBean(publishedQueryService.getPublishedModelRules(id, ruleCategory), ModelPublishedRulesRespVO.class));
    }
}
