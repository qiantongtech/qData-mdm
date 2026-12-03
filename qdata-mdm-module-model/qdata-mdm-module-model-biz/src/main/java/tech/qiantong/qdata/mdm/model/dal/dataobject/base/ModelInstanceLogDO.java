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
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 模型发布全流程日志 DO，对应 MODEL_INSTANCE_LOG。
 *
 * @author qdata
 */
@Data
@TableName("MODEL_INSTANCE_LOG")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ModelInstanceLogDO extends BaseEntity {

    /**
     * 日志ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对应的唯一发布实例
     */
    private Long instanceId;

    /**
     * 全流程内容中最后一条事件的序号，追加事件时递增
     */
    private Long sequenceNo;

    /**
     * 最近阶段：READ_CONFIG读取配置；CONFIG配置校验；BUILD构建结构；DIFF比较结构；
     * CHANGE变更校验；TARGET目标库校验；PLAN生成SQL计划；EXECUTE执行SQL；
     * VERIFY核验结果；COMPENSATE安全回撤；COMMIT保存正式结果；CLOSE结束流程
     */
    private String stage;

    /**
     * 最近状态：RUNNING进行中；SUCCEEDED成功；FAILED失败；UNKNOWN待核验；
     * SKIPPED跳过；NOT_EXECUTED未执行；EXECUTING执行中；COMPENSATING回撤中；
     * PARTIAL_FAILED部分失败；COMMIT_PENDING待保存正式结果
     */
    private String status;

    /**
     * 对应SQL计划编号，非SQL阶段为空
     */
    private Integer stepNo;

    /**
     * FORWARD或COMPENSATION，非SQL阶段为空
     */
    private String executionDirection;

    /**
     * 该步骤该方向第几次尝试，从1开始，非SQL阶段为空
     */
    private Integer attemptNo;

    /**
     * 全流程事件列表JSON，完整保留各阶段、SQL尝试、核验、错误和回撤记录
     */
    private String logContent;

    /**
     * 整个发布实例的开始时间
     */
    private Date startedTime;

    /**
     * 整个发布实例的结束时间，未结束时为空
     */
    private Date finishedTime;

    /**
     * 系统有效标志，1有效、0无效
     */
    private Boolean validFlag;

    /**
     * 系统逻辑删除标志，0未删除、1已删除；不删除实际物理表或字段
     */
    @TableLogic
    private Boolean delFlag;

}
