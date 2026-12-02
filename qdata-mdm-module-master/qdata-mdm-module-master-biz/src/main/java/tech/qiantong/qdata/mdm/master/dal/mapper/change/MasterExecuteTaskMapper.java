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

package tech.qiantong.qdata.mdm.master.dal.mapper.change;

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterExecuteTaskDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

import java.util.Date;
import java.util.List;

/** MASTER_EXECUTE_TASK 持久化 Mapper。 */
public interface MasterExecuteTaskMapper extends BaseMapperX<MasterExecuteTaskDO> {

    MasterExecuteTaskDO selectByRequestId(@Param("requestId") Long requestId);

    MasterExecuteTaskDO selectByExecutionId(@Param("executionId") String executionId);

    List<MasterExecuteTaskDO> selectPendingTasks();

    /** 抢占待执行任务；返回 1 表示抢占成功。 */
    int claimPending(@Param("id") Long id, @Param("workerId") String workerId,
                     @Param("leaseUntil") Date leaseUntil);

    int markSuccess(@Param("id") Long id, @Param("workerId") String workerId,
                    @Param("successCount") Integer successCount,
                    @Param("finishTime") Date finishTime);

    int markFailure(@Param("id") Long id, @Param("workerId") String workerId,
                    @Param("failCount") Integer failCount,
                    @Param("errorMessage") String errorMessage,
                    @Param("retryCount") Integer retryCount,
                    @Param("nextExecuteTime") Date nextExecuteTime,
                    @Param("taskStatus") String taskStatus);
}
