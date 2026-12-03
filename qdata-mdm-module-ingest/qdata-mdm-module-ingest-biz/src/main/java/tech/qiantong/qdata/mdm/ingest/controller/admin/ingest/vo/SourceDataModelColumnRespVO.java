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

package tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo;

import lombok.Data;

/**
 * 来源数据页面的模型业务字段响应对象，字段定义取自成功物化快照。
 *
 * @author chentangwen
 */
@Data
public class SourceDataModelColumnRespVO {

    /**
     * 模型字段 ID。
     */
    private Long id;

    /**
     * 字段所属模型 ID。
     */
    private Long modelId;

    /**
     * 页面显示名称，例如“物料编码”。
     */
    private String columnName;

    /**
     * 业务字段在已发布来源表中的物理列名，同时作为 modelData 中对应的 JSON 键。
     */
    private String columnCode;

    /**
     * 字段逻辑数据类型。
     */
    private String dataType;

    /**
     * 字段字符长度。
     */
    private Integer dataLength;

    /**
     * 数值字段的小数位数。
     */
    private Integer dataScale;

    /**
     * 是否为主键字段。
     */
    private Boolean primaryKeyFlag;

    /**
     * 是否必填，由物化列的可空标记转换。
     */
    private Boolean requiredFlag;

    /**
     * 是否唯一。
     */
    private Boolean uniqueFlag;

    /**
     * 是否为模型的名称字段，用于记录名称展示。
     */
    private Boolean nameFlag;
}
