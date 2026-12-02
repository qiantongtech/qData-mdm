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

package tech.qiantong.qdata.mdm.quality.api.qualityTaskInstance.dto;

import lombok.Data;

import java.util.Date;

/**
 * 主数据质量任务执行实例 DTO 对象 QUALITY_TASK_INSTANCE
 *
 * @author qdata
 * @date 2026-09-22
 */
@Data
public class QualityTaskInstanceRespDTO {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 质量任务ID */
    private Long qualityTaskId;

    /** 质量任务编码 */
    private String taskCode;

    /** 主数据模型ID */
    private Long modelId;

    /** 主数据模型版本 */
    private String modelVersion;

    /** 实例编号 */
    private String executionNo;

    /** 负责人用户 ID */
    private String personCharge;

    /** 负责人电话 */
    private String contactNumber;

    /** 触发方式：1人工执行、2定时执行 */
    private String triggerType;

    /** 执行结果：1执行中、2失败、3部分成功、4成功 */
    private String status;

    /** 本次执行开始时间 */
    private Date startTime;

    /** 本次执行结束时间 */
    private Date endTime;

    /** 检查数据记录数 */
    private Long totalCount;

    /** 通过数据记录数 */
    private Long passCount;

    /** 问题数据记录数 */
    private Long failCount;

    /** 执行失败说明 */
    private String errorMessage;

    /** 是否有效；0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志：0未删除，1已删除 */
    private Boolean delFlag;


}
