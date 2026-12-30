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

package tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTask;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.ClobTypeHandler;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 整改任务审批记录 DO 对象 QUALITY_ISSUE_TASK_APPROVAL
 *
 * @author qdata
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "QUALITY_ISSUE_TASK_APPROVAL", autoResultMap = true)
public class QualityIssueTaskApprovalDO extends BaseEntity {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 整改任务 ID */
    private Long taskId;

    /** 审批单号 */
    private String approvalNo;

    /** 流程实例 ID */
    private String processInstanceId;

    /** 申请人用户 ID */
    private Long applicantId;

    /** 申请人名称 */
    private String applicantName;

    /** 申请时间 */
    private Date applyTime;

    /** 流程审批状态，取审批状态枚举的编码 */
    private String status;

    /** 审批意见 */
    private String opinion;

    /** 审批结束时间 */
    private Date endTime;

    /** 提交时的整改快照 JSON，仅详情查询时单独读取 */
    @TableField(select = false, typeHandler = ClobTypeHandler.class)
    private String contentJson;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    @TableLogic
    private Boolean delFlag;
}
