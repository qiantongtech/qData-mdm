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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelInstanceHistoryRespVO;
import tech.qiantong.qdata.mdm.model.service.base.IModelInstanceService;

import javax.annotation.Resource;
import java.util.List;

/**
 * 模型发布实例Controller，与模型版本查询分别维护。
 */
@Tag(name = "模型发布实例")
@RestController
@RequestMapping("/model/base/instance")
@Validated
public class ModelInstanceController extends BaseController {

    /**
     * 读取当前模型的真实物化发布记录，包含成功、失败和进行中的记录。
     */
    @Resource
    private IModelInstanceService modelInstanceService;

    /**
     * 按模型ID查询发布历史，沿用模型详情查询权限，列表在前端分页。
     */
    @Operation(summary = "查询模型物化发布历史")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping("/list")
    public CommonResult<List<ModelInstanceHistoryRespVO>> list(@RequestParam("modelId") Long modelId) {
        return CommonResult.success(BeanUtils.toBean(modelInstanceService.getModelInstanceHistory(modelId), ModelInstanceHistoryRespVO.class));
    }
}
