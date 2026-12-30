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

package tech.qiantong.qdata.mdm.master.dal.dataobject.change;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 主数据变更执行任务，对应 MASTER_EXECUTE_TASK。
 *
 * <p>一条已通过的 MASTER_CHANGE_REQUEST 只创建一条任务；执行重试复用
 * executionId，不重新生成申请或执行标识。</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("MASTER_EXECUTE_TASK")
public class MasterExecuteTaskDO extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联 MASTER_CHANGE_REQUEST.ID。 */
    private Long requestId;

    /** 与申请表一致的执行幂等标识。 */
    private String executionId;

    /** 提交时锁定的物化实例 ID。 */
    private Long instanceId;

    /** 0 待执行、1 执行中、2 成功、3 部分成功、4 失败、5 待确认。 */
    private String taskStatus;

    private Integer totalCount;
    private Integer successCount;
    private Integer failCount;
    private Integer retryCount;
    private Integer maxRetryCount;
    private Date nextExecuteTime;
    private Date startTime;
    /** 流程审批通过后，本次执行统一使用的正式数据写入时间。 */
    @TableField(exist = false)
    private Date writeTime;
    private Date finishTime;
    private String workerId;
    private Date leaseUntil;
    private String errorMessage;

    /** 数据库字符值 0/1。 */
    private Boolean validFlag;

    /** 数据库字符值 0/1。 */
    @TableLogic
    private Boolean delFlag;
}
