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

package tech.qiantong.qdata.mdm.master.api.instance.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 可用物化实例及同一次成功发布的模型字段配置。
 */
@Data
public class MasterModelRespDTO {
    /** 模型物化实例 ID。 */
    private Long instanceId;
    /** 主数据模型 ID。 */
    private Long modelId;
    /** 成功发布实例使用的模型版本 ID。 */
    private Long modelVersionId;
    /** 模型编码。 */
    private String modelCode;
    /** 模型名称。 */
    private String modelName;
    /** 模型类型。 */
    private String modelType;
    /** 所属主数据域名称。 */
    private String domainName;
    /** 版本号。 */
    private String versionNo;
    /** 同一次成功发布的目标数据源。 */
    private Long datasourceId;
    /** 物理表所属数据库模式。 */
    private String schemaName;
    /** 模型物化后的物理表名称。 */
    private String physicalTableName;
    /** 列表字段键到成功物化真实列名的绑定，不由前端提供。 */
    private Map<String, String> columnMappings;
    /** 同一次成功发布的模型字段配置。 */
    private List<MasterFieldRespDTO> fields;
}
