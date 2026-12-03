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

import java.util.*;
import lombok.Data;

/**
 * 接入任务来源字段与目标模型字段的映射及转换配置对象。
 *
 * @author chentangwen
 */
@Data
public class IngestTaskMappingVO {

    /**
     * 来源字段名称。
     */
    private String sourceFieldName;

    /**
     * 来源字段数据类型。
     */
    private String sourceFieldType;

    /**
     * 为空表示不写入模型，来源字段仍可用于记录唯一标识。
     */
    private Long targetFieldId;

    /**
     * 字段转换类型：0 不处理，1 类型转换，2 去空格，3 空值处理，4 固定值，5 值映射，6 日期处理。
     */
    private String transformType;

    /**
     * 与转换类型对应的参数配置。
     */
    private Map<String, Object> transformConfig;

    /**
     * 字段映射说明。
     */
    private String remark;
}
