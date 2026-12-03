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

package tech.qiantong.qdata.mdm.quality.api.qualityIssueTask.dto;

import lombok.Data;

import java.util.Date;

/**
 * 问题整改任务 DTO 对象 QUALITY_ISSUE_TASK
 *
 * @author qdata
 * @date 2026-09-23
 */
@Data
public class QualityIssueTaskRespDTO {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 整改任务编号 */
    private String taskNo;

    /** 质量问题ID */
    private Long issueId;

    /** 主数据模型ID */
    private Long modelId;

    /** 主数据模型版本 */
    private String modelVersion;

    /** 数据记录ID */
    private Long masterRecordId;

    /** 整改负责人用户 ID */
    private Long assigneeId;

    /** 整改任务状态：1待处理、2处理中、3已完成、4已取消； */
    private String status;

    /** 整改说明 */
    private String requirement;

    /** 整改时间 */
    private Date rectificationTime;

    /** 是否有效；0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志：0未删除，1已删除 */
    private Boolean delFlag;


}
