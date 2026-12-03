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

package tech.qiantong.qdata.mdm.model.dal.dataobject.base;

import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * 模型发布实例 DO，对应 MODEL_INSTANCE。
 *
 * @author qdata
 */
@Data
@TableName(value = "MODEL_INSTANCE")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("MODEL_INSTANCE_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ModelInstanceDO extends BaseEntity {

    /** 发布记录ID，一次根模型整体发布对应一条记录 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布根模型ID */
    private Long modelId;

    /** 本次工作版本ID；读取失败时可为空，执行DDL前必须完整 */
    private Long modelVersionId;

    /** 目标数据源ID；解析失败时可为空，执行DDL前必须完整 */
    private Long datasourceId;

    /** 本次发布执行状态，与模型版本业务状态分开 */
    private String status;

    /** 上一成功发布记录ID，首次为空 */
    private Long baseInstanceId;

    /** 当前阶段，页面显示发布进度 */
    private String currentStage;

    /** 本次发布开始时间 */
    private Date startedTime;

    /** 本次发布最终结束时间，未决任务可为空 */
    private Date finishedTime;

    /** 整体成功发布时间，失败为空 */
    private Date publishedTime;

    /** 实际执行的SQL汇总JSON，含顺序、方向与尝试；零DDL为空 */
    private String executedSql;

    /** FIRST_PUBLISH/STRUCTURE_CHANGE/METADATA_ONLY/DISABLE/MIXED/NO_CHANGE */
    private String changeStatus;

    /** 变化明细JSON：对象、属性、旧值、新值、是否涉及DDL */
    private String changeContent;

    /** 点击发布时保存的完整模型配置；成功后作为正式模型读取依据 */
    private String modelSnapshot;

    /** 目标完整结构及正向/补偿SQL计划JSON，含前后置核验条件和目标连接指纹 */
    private String executionPlan;

    /** 模型配置及执行计划JSON格式版本 */
    private Integer structureFormatVersion;

    /** 执行计划内完整目标结构标准化后的SHA-256摘要，构建后填写 */
    private String structureHash;

    /** 主要失败原因，不另设ERROR_CODE */
    private String failureReason;

    /** 主要失败所在阶段 */
    private String failedStage;

    /** NOT_REQUIRED/PENDING/RUNNING/SUCCEEDED/FAILED/RETAINED */
    private String compensationStatus;

    /** 失败或补偿后已确认的残留物理效果JSON，不写入成功结构 */
    private String remainingEffects;

    /** 权威主表 Schema，已发布实例关联查询返回 */
    @TableField(exist = false)
    private String authoritySchemaName;

    /** 权威主表名，关联物化表返回 */
    @TableField(exist = false)
    private String authorityTableName;

    /** 权威主表元数据ID，用于批量读取当前页统计系统列 */
    @TableField(exist = false)
    private Long authorityTableId;
}
