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

package tech.qiantong.qdata.mdm.ingest.utils.task;

import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/**
 * 接入任务的失败重试策略。
 */
public final class IngestRunPolicy {
    /**
     * 禁止实例化，仅通过静态方法执行重试。
     */
    private IngestRunPolicy() {
    }

    /**
     * 在调用方允许时重试失败操作；取消或线程中断时立即退出。
     *
     * @param operation 待执行的操作，成功后不再重试
     * @param retries 首次执行失败后允许的重试次数
     * @param intervalSeconds 重试前等待的秒数
     * @param retryAllowed 失败后检查操作是否还能安全重试
     * @param beforeRetry 等待前执行的回调，接收从 1 开始的重试次数
     * @throws CancellationException 操作取消或线程中断
     */
    public static void retry(Runnable operation, int retries, int intervalSeconds,
                             BooleanSupplier retryAllowed, IntConsumer beforeRetry) {
        for (int attempt = 0; ; attempt++) {
            if (Thread.currentThread().isInterrupted()) throw new CancellationException("任务执行已中断");
            try {
                operation.run();
                return;
            } catch (CancellationException ex) {
                throw ex;
            } catch (RuntimeException ex) {
                if (attempt >= retries || !retryAllowed.getAsBoolean()) throw ex;
                beforeRetry.accept(attempt + 1);
                try {
                    Thread.sleep(intervalSeconds * 1000L);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new CancellationException("任务重试等待已中断");
                }
            }
        }
    }
}
