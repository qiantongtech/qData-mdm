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

/**
 * 当前模型字段的只读配置。
 */
@Data
public class MasterFieldRespDTO {
    /** 主键 ID。 */
    private Long id;
    /** 字段编码。 */
    private String code;
    /** 名称。 */
    private String name;
    /** 字段注释，可与展示名称分别提供。 */
    private String comment;
    /** 字段类别。 */
    private String category;
    private String dataType;
    /** 是否为模型名称字段。 */
    private Boolean nameField;
    /** 是否必填。 */
    private Boolean required;
    /** 是否要求唯一。 */
    private Boolean unique;
    private Long dataLength;
    private Long dataScale;
    /** 字段默认值。 */
    private String defaultValue;
    private Integer sortOrder;
    /** 成功发布配置中的参考数据类型ID。 */
    private Long dictTypeId;
    /** 成功发布配置中的编码方案版本ID。 */
    private Long encodingVersionId;
    /** 成功发布的分类/关联配置。 */
    private Long relatedModelId;
    private String relatedCode;
    private String displayCode;
    private String nodeRule;
    private String displayMode;
}
