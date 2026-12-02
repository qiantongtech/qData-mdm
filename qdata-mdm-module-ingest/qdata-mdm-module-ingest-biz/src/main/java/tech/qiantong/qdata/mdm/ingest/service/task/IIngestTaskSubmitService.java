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

package tech.qiantong.qdata.mdm.ingest.service.task;

import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestTaskRunRespVO;

/**
 * 人工和定时执行的统一提交入口。
 *
 * @author chentangwen
 */
public interface IIngestTaskSubmitService {

    /**
     * 在独立事务中创建运行实例并占用任务，提交后再派发异步执行。
     *
     * @param taskId 接入任务 ID
     * @param triggerType 实际触发方式，人工或定时
     * @param operator 操作人
     * @return 已受理的实例，不代表执行已完成
     * @throws ServiceException 任务不可执行、重复提交或异步派发失败
     */
    IngestTaskRunRespVO submit(Long taskId, String triggerType, String operator);

    /**
     * 为本进程排队和执行中的实例续期，并回收超过租期的运行占用。
     *
     * <p>失去占用的实例不再续期；恢复时保留已有终态，未结束的实例标记为失败。
     * 回收占用不会立即终止旧线程，执行服务在后续写入前复核实例归属。</p>
     */
    void maintainRuns();
}
