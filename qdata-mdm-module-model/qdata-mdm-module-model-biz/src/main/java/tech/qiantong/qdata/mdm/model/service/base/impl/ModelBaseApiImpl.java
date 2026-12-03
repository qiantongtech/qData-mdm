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

package tech.qiantong.qdata.mdm.model.service.base.impl;

import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.model.base.dto.ModelBaseRespDTO;
import tech.qiantong.qdata.mdm.model.service.base.IModelBaseService;
import tech.qiantong.qdata.mdm.model.service.base.service.ModelBaseApi;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 与模型定义列表复用相同的版本映射和归属位置装配。
 */
@Service
public class ModelBaseApiImpl implements ModelBaseApi {

    @Resource
    private IModelBaseService modelBaseService;

    @Override
    public List<ModelBaseRespDTO> getModelBaseList(Collection<Long> modelIds) {
        return modelBaseService.getModelBaseListByIds(modelIds).stream()
                .map(model -> BeanUtils.toBean(model, ModelBaseRespDTO.class))
                .collect(Collectors.toList());
    }
}
