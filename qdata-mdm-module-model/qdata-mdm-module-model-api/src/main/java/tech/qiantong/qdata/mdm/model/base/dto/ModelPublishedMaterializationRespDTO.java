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

package tech.qiantong.qdata.mdm.model.base.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 最近成功模型的目标数据库和完整物化记录；不包含连接凭证或执行计划。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ModelPublishedMaterializationRespDTO extends ModelPublishedRespDTO {
    /**
     * 本次成功发布使用的数据源ID。
     */
    private Long datasourceId;
    /**
     * 当前数据连接配置中的数据库类型。
     */
    private String databaseType;
    /**
     * 当前数据库版本；未实际读取时为空，不使用发布时的历史版本。
     */
    private String databaseVersion;
    /**
     * 当前数据连接配置中的数据库名。
     */
    private String databaseName;
    /**
     * 当前数据连接配置解析出的Schema，可为空。
     */
    private String schemaName;
    /**
     * 同一成功实例的来源、权威主子表，停用对象保留并带enabledFlag。
     */
    private List<ModelPublishedMaterializedTableRespDTO> tables = new ArrayList<>();
}
