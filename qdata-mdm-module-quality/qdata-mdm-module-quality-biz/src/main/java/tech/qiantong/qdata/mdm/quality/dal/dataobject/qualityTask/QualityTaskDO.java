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

package tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityTask;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 主数据质量任务 DO 对象 QUALITY_TASK
 *
 * @author qdata
 * @date 2026-09-22
 */
@Data
@TableName(value = "QUALITY_TASK")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("QUALITY_TASK_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class QualityTaskDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 质量任务编码 */
    private String taskCode;

    /** 质量任务名称 */
    private String taskName;

    /** 负责人用户ID，关联系统用户。 */
    private Long responsibleUserId;

    /** 主数据模型ID */
    private Long modelId;

    /** 主数据模型版本 */
    private String modelVersion;

    /** 数据范围类型：1全部权威主数据、2按条件筛选 */
    private String dataScopeType;

    /** 数据范围条件配置JSON */
    private String dataScopeConfig;

    /** 是否启用定时执行：0否、1是 */
    private String scheduleFlag;

    /** 定时执行配置JSON */
    private String scheduleConfig;

    /** 任务状态：1启用、2停用 */
    private String status;

    /** 最近一次实际启动执行的时间 */
    private Date lastRunTime;

    /** 最近一次运行状态：1执行中、2失败、3部分成功、4成功 */
    private String lastRunStatus;
    /** 最近一次运行结果 */
    private String lastResult;

    /** 最近一次已结束执行的耗时，不持久化。 */
    @TableField(exist = false)
    private Long lastRunDurationMs;

    /** 是否有效；0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志：0未删除，1已删除 */
    @TableLogic
    private Boolean delFlag;


}
