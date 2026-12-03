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

package tech.qiantong.qdata.mdm.merge.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import tech.qiantong.qdata.mdm.merge.service.detect.IMergeDetectScheduleService;

import javax.annotation.Resource;

/**
 * 应用启动后恢复重复检测 Quartz 配置，并定期校正。
 *
 * @author chentangwen
 */
@Slf4j
@Configuration
public class MergeDetectScheduleConfig {

    private static final long RECONCILE_INTERVAL_MILLIS = 60000L;

    @Resource
    private IMergeDetectScheduleService scheduleService;

    /** 重复检测使用有界线程池，提交失败时保留失败实例。 */
    @Bean("mergeDetectTaskExecutor")
    public ThreadPoolTaskExecutor mergeDetectTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("merge-detect-run-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        return executor;
    }

    @Bean
    public ThreadPoolTaskScheduler mergeDetectScheduleReconciler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("merge-detect-schedule-");
        return scheduler;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void restoreSchedules() {
        reconcileSchedules();
        mergeDetectScheduleReconciler().scheduleWithFixedDelay(this::reconcileSchedules,
                RECONCILE_INTERVAL_MILLIS);
    }

    private void reconcileSchedules() {
        try {
            scheduleService.reconcile();
        } catch (Exception ex) {
            log.error("重复检测调度校正失败，稍后重试", ex);
        }
    }
}
