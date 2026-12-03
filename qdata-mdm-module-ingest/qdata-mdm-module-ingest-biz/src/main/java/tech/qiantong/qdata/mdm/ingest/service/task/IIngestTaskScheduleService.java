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

/**
 * 根据接入任务配置维护 Quartz 调度。
 *
 * @author chentangwen
 */
public interface IIngestTaskScheduleService {

    /**
     * 在配置事务成功提交后同步调度；未启用事务同步时立即执行。
     * 批量同步时逐条处理，全部尝试后再报告失败，不回滚已提交的配置。
     *
     * @param taskIds 待同步的接入任务 ID
     */
    void syncAfterCommit(Long... taskIds);

    /**
     * 在独立事务中锁定任务记录，根据当前配置同步关联调度。
     *
     * @param taskId 接入任务 ID，可以是需要清理调度的已删除任务 ID
     */
    void synchronize(Long taskId);

    /**
     * 逐条校正任务调度，单条失败仅记录日志。
     * 扫描范围包含已删除的任务，以清理残留调度。
     */
    void reconcile();
}
