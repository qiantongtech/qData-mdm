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

package tech.qiantong.qdata.mdm.ingest.api.datasource;

import tech.qiantong.qdata.mdm.ingest.api.datasource.dto.IngestDatasourceRespDTO;

/**
 * 供其他后端模块读取数据源连接配置的公共接口。
 * <p>
 * 调用方通过本接口及返回 DTO 获取配置，具体查询由 ingest-biz 模块实现。
 *
 */
public interface IngestDatasourceApi {

    /**
     * 根据数据源 ID 查询连接配置信息，供调用方访问目标数据库时使用。
     * <p>
     * 本接口仅提供配置查询，不建立目标数据库连接；数据源是否启用由调用方校验。
     *
     * @param datasourceId 数据源 ID
     * @return 数据源连接配置信息
     */
    IngestDatasourceRespDTO getDatasource(Long datasourceId);
}
