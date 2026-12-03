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

package tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo;

import lombok.Data;

/**
 * 接入任务字段映射使用的目标模型字段响应对象。
 *
 * @author chentangwen
 */
@Data
public class IngestModelFieldRespVO {

    /**
     * 目标模型字段 ID。
     */
    private Long id;

    /**
     * 模型字段显示名称。
     */
    private String columnName;

    /**
     * 模型字段编码。
     */
    private String columnCode;

    /**
     * 模型字段分类编码，与模型字段定义保持一致。
     */
    private String columnCategory;

    /**
     * 字段数据类型。
     */
    private String dataType;

    /**
     * 字段数据长度。
     */
    private Integer dataLength;

    /**
     * 数值字段的小数位数。
     */
    private Integer dataScale;
}
