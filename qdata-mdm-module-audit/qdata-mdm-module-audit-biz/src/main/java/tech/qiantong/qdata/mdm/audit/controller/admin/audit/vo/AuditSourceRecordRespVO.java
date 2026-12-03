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

package tech.qiantong.qdata.mdm.audit.controller.admin.audit.vo;

import java.util.List;
import lombok.Data;

/** 参与形成权威主数据的一条来源记录。 */
@Data
public class AuditSourceRecordRespVO {
    private String id;
    private Long relationId;
    private String system;
    private String sourceSystemId;
    private String sourceSystemCode;
    private String sourceSystemDescription;
    private Integer sourceSystemTrustScore;
    private String status;
    private String established;
    private String changed;
    private List<AuditSourceRecordFieldRespVO> fields;
}
