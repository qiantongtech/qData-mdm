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

/** 操作审计列表行和详情。 */
@Data
public class AuditOperationTraceRespVO {
    private Long id;
    /** 来源表类型与来源主键共同标识事件，防止跨表ID相同。 */
    private String sourceType;
    private String eventKey;
    private Long sourceId;
    private Long modelId;
    private Long modelVersionId;
    private Long masterRecordId;
    private Long changeId;
    private String modelDisplayName;
    private String modelBusinessCode;
    private String modelType;
    private String modelIcon;
    private String modelDescription;
    private String modelVersionNo;
    private String projectName;
    private String projectIcon;
    private String layerName;
    private String masterDataName;
    private String masterDataCode;
    private String masterLifecycle;
    private String masterVersion;
    private String scope;
    private String operateId;
    private String objectType;
    private String objectId;
    private String objectName;
    private String modelName;
    private String modelCode;
    private String type;
    private String operatorName;
    private String operatorPhone;
    private String operateResult;
    private String operateTime;
    private String businessScope;
    private String functionName;
    private String moduleCode;
    private Integer affectCount;
    private List<Map<String, Object>> affectedRows;
    private String modelVersion;
    private String operateDesc;
}
