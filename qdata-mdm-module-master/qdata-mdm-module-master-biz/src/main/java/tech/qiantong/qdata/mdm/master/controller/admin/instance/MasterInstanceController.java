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

package tech.qiantong.qdata.mdm.master.controller.admin.instance;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterInstanceRespDTO;
import tech.qiantong.qdata.mdm.master.controller.admin.instance.vo.MasterInstancePageReqVO;
import tech.qiantong.qdata.mdm.master.controller.admin.instance.vo.MasterInstanceRespVO;
import tech.qiantong.qdata.mdm.master.service.instance.IMasterInstanceService;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 可用主数据模型实例入口查询。
 */
@Tag(name = "主数据模型实例")
@RestController
@RequestMapping("/master/instance")
@Validated
public class MasterInstanceController extends BaseController {

    @Resource
    private IMasterInstanceService masterInstanceService;

    @Operation(summary = "查询主数据模型实例入口列表")
    @PreAuthorize("@ss.hasPermi('master:instance:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MasterInstanceRespVO>> list(
            @Valid MasterInstancePageReqVO pageReqVO) {
        PageResult<MasterInstanceRespDTO> page = masterInstanceService.getInstancePage(pageReqVO);
        return CommonResult.success(BeanUtils.toBean(page, MasterInstanceRespVO.class));
    }

}
