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

package tech.qiantong.qdata.mdm.master.service.change;

import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterExecuteTaskDO;

/** 主数据变更执行任务服务。 */
public interface IMasterExecuteTaskService {

    /**
     * 为一条已通过申请创建待执行任务。重复调用具有幂等性。
     *
     * @param requestId 申请 ID
     * @return 已存在或新建的任务 ID
     */
    Long createPendingTask(Long requestId);

    MasterExecuteTaskDO getByRequestId(Long requestId);

    MasterExecuteTaskDO getByExecutionId(String executionId);

    /** 供 Quartz 补扫调用，执行当前可领取的单条新增、修改任务及到期的结果补写任务。 */
    int executePendingTasks();

    /** 事件触发与 Quartz 补扫共用的执行入口，支持普通模型单条 CREATE/UPDATE 及其子模型变更。 */
    boolean executeTask(Long taskId);
}
