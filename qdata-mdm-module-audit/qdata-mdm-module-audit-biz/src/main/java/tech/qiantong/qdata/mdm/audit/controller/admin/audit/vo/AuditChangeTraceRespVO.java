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
import java.util.Map;
import lombok.Data;

/** 变更历史详情；字段快照由各模型决定。 */
@Data
public class AuditChangeTraceRespVO {
    private String id;
    private Long recordId;
    private String operateId;
    private Long modelId;
    private Long masterRecordId;
    private Long modelVersionId;
    private String model;
    private String code;
    private String name;
    private String businessCode;
    private String type;
    private String category;
    private String result;
    private String time;
    private String summary;
    /** 本次变更记录保存的操作人，未记录时保持空值。 */
    private Long operatorId;
    private String operatorName;
    /** 根据操作人ID关联的当前联系电话。 */
    private String operatorPhone;
    private List<Map<String, Object>> fields;
    private Map<String, Object> lifecycle;
}
