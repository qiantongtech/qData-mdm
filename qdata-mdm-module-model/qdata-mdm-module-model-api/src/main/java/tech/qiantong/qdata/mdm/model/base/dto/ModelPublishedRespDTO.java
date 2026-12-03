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

import java.util.Date;
import java.util.Map;

/**
 * 已发布模型的基础信息；不包含字段、子模型、物化SQL或连接配置。
 */
@Data
public class ModelPublishedRespDTO {
    /**
     * 主模型ID。
     */
    private Long id;
    /**
     * 成功发布时的模型编码。
     */
    private String code;
    /**
     * 成功发布时的模型名称。
     */
    private String name;
    /**
     * 成功发布时所属主数据域ID。
     */
    private Long projectId;
    /**
     * 成功发布时关联的主数据域的当前展示名称，不随模型草稿归属变化。
     */
    private String domainName;
    /**
     * 成功发布时所属模型目录ID。
     */
    private Long layerId;
    /**
     * 成功发布时的模型类型。
     */
    private String type;
    /**
     * 成功发布时的模型说明。
     */
    private String description;
    /**
     * 本次返回内容对应的成功发布实例ID。
     */
    private Long instanceId;
    /**
     * 本次返回内容对应的成功版本ID。
     */
    private Long versionId;
    /**
     * 成功发布时的版本号。
     */
    private String versionNo;
    /**
     * 本次成功发布时间。
     */
    private Date publishedTime;

    /** 卡片分页统计使用的数据源ID。 */
    private Long authorityDatasourceId;

    /** 按数据源ID从当前数据连接配置解析的权威主表Schema，可为空。 */
    private String authoritySchemaName;

    /** 分页查询关联的权威主表名。 */
    private String authorityTableName;

    /** 卡片统计系统字段到发布时实际列名的映射，保留数据库大小写。 */
    private Map<String, String> authorityStatisticsColumns;
}
