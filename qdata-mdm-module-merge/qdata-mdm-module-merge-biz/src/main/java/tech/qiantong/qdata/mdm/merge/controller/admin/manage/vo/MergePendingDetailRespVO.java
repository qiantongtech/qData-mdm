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

package tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo;

import lombok.Data;

import java.util.Date;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 待提交结果详情
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
public class MergePendingDetailRespVO {
    private Long id;
    private Long modelId;
    private String modelName;
    private String modelCode;
    private String businessName;
    /** 当前审批实例对应的提交原因。 */
    private String submitReason;
    private Long modelVersionId;
    private String modelVersionNo;
    private Long modelVersionStatus;
    private String taskName;
    private String remark;
    private String scopeType;
    private Integer sourceCount;
    private BigDecimal maxMatchScore;
    private Integer ruleCount;
    private Date transferTime;
    private Long objectGroupId;
    private Long mergeRecordId;
    private String processType;
    private String groupNo;
    private String groupType;
    private String status;
    private String qualityStatus;
    private Integer resultVersionNo;
    private String resultData;
    private Long qualityLogId;
    private String qualityMessage;
    private String qualityDetail;
    private String errorMessage;
    private String rejectionReason;
    private String flowInstanceId;
    private Long requestId;
    private Long targetRecordId;
    private Long resultRecordId;
    private Long resultVersionId;
    /** 本次生效的正式版本编号，与合并结果修订号区分。 */
    private String effectiveVersionNo;
    /** 本次正式版本的业务字段快照，按合并字段路径返回。 */
    private Map<String, Object> effectiveData;
    /** 当前权威记录有效的来源映射数量。 */
    private Long sourceMappingCount;
    private Date confirmTime;
    /** 最近更新时间，供合并详情摘要展示。 */
    private Date updateTime;
    private List<MergePendingFieldRespVO> fields;
}
