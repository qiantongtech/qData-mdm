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

package tech.qiantong.qdata.mdm.master.dal.dto.source;

import lombok.Data;

/**
 * MASTER_FIELD_SOURCE_REL 固定字段来源查询结果。
 */
@Data
public class MasterFieldSourceDTO {

    /** 权威主数据字段路径。 */
    private String fieldPath;

    /** 来源记录字段路径。 */
    private String sourceFieldPath;

    /** 来源系统名称。 */
    private String sourceSystemName;

    /** 来源记录 ID。 */
    private Long sourceRecordId;

    /** 来源记录版本 ID。 */
    private Long sourceVersionId;
}
