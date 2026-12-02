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

package tech.qiantong.qdata.mdm.model.service.base.service;

import tech.qiantong.qdata.mdm.model.base.dto.ModelBaseRespDTO;

import java.util.Collection;
import java.util.List;

/**
 * 向其他模块提供当前模型定义的展示信息，不加载字段、子模型或物化配置。
 */
public interface ModelBaseApi {

    /**
     * 按 ID 批量查询模型、版本和归属位置；不存在或已删除的模型不返回。
     */
    List<ModelBaseRespDTO> getModelBaseList(Collection<Long> modelIds);
}
