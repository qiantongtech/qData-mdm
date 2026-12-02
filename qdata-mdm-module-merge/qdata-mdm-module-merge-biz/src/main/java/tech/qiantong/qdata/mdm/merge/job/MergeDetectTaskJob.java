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

package tech.qiantong.qdata.mdm.merge.job;

import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import tech.qiantong.qdata.mdm.common.utils.spring.SpringUtils;
import tech.qiantong.qdata.mdm.merge.service.detect.IMergeDetectService;

/**
 * Quartz 重复检测任务入口，执行记录由重复检测实例维护。
 *
 * @author chentangwen
 */
@Slf4j
@DisallowConcurrentExecution
public class MergeDetectTaskJob implements Job {

    public static final String TASK_ID = "taskId";

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        long taskId = context.getMergedJobDataMap().getLong(TASK_ID);
        try {
            log.info("触发重复检测定时任务，taskId={}", taskId);
            Long instanceId = SpringUtils.getBean(IMergeDetectService.class).executeScheduled(taskId, 0L, "系统调度");
            log.info("重复检测定时任务已提交，taskId={}, instanceId={}", taskId, instanceId);
        } catch (Exception ex) {
            throw new JobExecutionException("重复检测定时任务执行失败，taskId=" + taskId, ex, false);
        }
    }
}
