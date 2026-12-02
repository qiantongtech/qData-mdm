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

package tech.qiantong.qdata.mdm.ingest.dal.dataobject.ingest;

import lombok.Data;

/**
 * 来源数据查询使用的关联对象信息，承载来源系统、主数据域、目录或模型的基础属性。
 *
 * @author chentangwen
 */
@Data
public class SourceDataReferenceRow {

    /**
     * 关联对象 ID。
     */
    private Long id;

    /**
     * 关联对象编码。
     */
    private String code;

    /**
     * 关联对象名称。
     */
    private String name;

    /**
     * 关联对象图标路径。
     */
    private String icon;

    /**
     * 关联对象业务说明。
     */
    private String description;

    /**
     * 所属主数据域 ID。
     */
    private Long projectId;

    /**
     * 所属模型目录 ID。
     */
    private Long layerId;

    /**
     * 上级目录或模型 ID。
     */
    private Long parentId;
}
