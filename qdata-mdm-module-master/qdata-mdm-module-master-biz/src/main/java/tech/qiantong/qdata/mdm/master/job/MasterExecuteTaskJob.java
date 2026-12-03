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

package tech.qiantong.qdata.mdm.master.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.master.service.change.IMasterExecuteTaskService;

/**
 * Quartz 补扫入口，调用目标为 masterExecuteTaskJob.execute()。
 * 执行周期、启停和禁止并发由 SYSTEM_JOB 配置，扫描异常交给统一调度日志记录。
 */
@Slf4j
@Component("masterExecuteTaskJob")
@RequiredArgsConstructor
public class MasterExecuteTaskJob {
    private final IMasterExecuteTaskService executeTaskService;

    public void execute() {
        int completed = executeTaskService.executePendingTasks();
        if (completed > 0) {
            log.info("主数据任务补扫完成，成功处理 {} 个任务", completed);
        }
    }
}

