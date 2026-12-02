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

package tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssue;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueInfo.QualityIssueInfoDO;

import java.util.Date;
import java.util.List;

/**
 * 问题数据 DO 对象 QUALITY_ISSUE
 *
 * @author qdata
 * @date 2026-09-23
 */
@Data
@TableName(value = "QUALITY_ISSUE")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("QUALITY_ISSUE_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class QualityIssueDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 编号 */
    private String issueCode;

    /** 主数据模型ID */
    private Long modelId;

    /** 主数据记录ID */
    private Long masterRecordId;

    /** 最近发现问题的质量任务执行实例ID */
    private Long qualityTaskInstanceId;

    /** 质量任务名称 */
    @TableField(exist = false)
    private String qualityTaskName;

    /** 主数据模型版本 */
    @TableField(exist = false)
    private String modelVersion;

    /** 问题状态：1待处理、2整改中、3已关闭 */
    private String status;

    /** 首次发现时间 */
    private Date firstFoundTime;

    /** 最近一次发现时间 */
    private Date lastFoundTime;

    /** 人工关闭问题时间 */
    private Date closeTime;

    /** 人工关闭用户ID */
    private Long closerId;

    /** 整改情况 */
    private String rectificationStatus;

    /** 是否有效；0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志：0未删除，1已删除 */
    @TableLogic
    private Boolean delFlag;

    /** 问题明细，仅用于结果展示 */
    @TableField(exist = false)
    private List<QualityIssueInfoDO> qualityIssueInfoList;
}
