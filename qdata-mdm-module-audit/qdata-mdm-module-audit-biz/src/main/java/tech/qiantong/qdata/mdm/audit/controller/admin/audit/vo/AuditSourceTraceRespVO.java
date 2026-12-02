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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.util.List;
import lombok.Data;

/** 来源追溯详情；来源字段随模型变化。 */
@Data
public class AuditSourceTraceRespVO {
    private String id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long modelId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long modelVersionId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long masterRecordId;
    private String model;
    private String modelCode;
    private String modelType;
    private String modelIcon;
    private String modelDescription;
    private String modelVersionNo;
    private String projectName;
    private String projectIcon;
    private String layerName;
    private String name;
    private String code;
    private String mode;
    private String systems;
    private String sourceRecordId;
    private List<String> sourceRecordIds;
    private String updated;
    private String lifecycle;
    private List<AuditSourceAuthorityFieldRespVO> fields;
    private List<AuditSourceRecordRespVO> records;
}
