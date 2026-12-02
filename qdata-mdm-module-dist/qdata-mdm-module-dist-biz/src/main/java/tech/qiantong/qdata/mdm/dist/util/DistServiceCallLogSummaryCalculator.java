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

package tech.qiantong.qdata.mdm.dist.util;

import tech.qiantong.qdata.mdm.dist.controller.admin.service.vo.DistServiceCallLogSummaryRespVO;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.service.DistServiceCallLogDO;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 根据调用日志计算服务调用统计
 */
public final class DistServiceCallLogSummaryCalculator {
    private DistServiceCallLogSummaryCalculator() {
    }

    /**
     * 次数按最近七天统计，最近调用摘要从全部记录中选取。
     */
    public static DistServiceCallLogSummaryRespVO calculate(List<DistServiceCallLogDO> calls, Date now) {
        long start = now.getTime() - TimeUnit.DAYS.toMillis(7);
        long callCount = 0;
        long successCount = 0;
        long failureCount = 0;
        for (DistServiceCallLogDO call : calls) {
            Date callTime = call.getCallTime();
            if (callTime == null || callTime.getTime() < start || callTime.after(now)) {
                continue;
            }
            callCount++;
            // 其他结果值只计入总次数，不归入成功或失败次数。
            if ("SUCCESS".equalsIgnoreCase(call.getCallResult())) {
                successCount++;
            } else if ("FAILURE".equalsIgnoreCase(call.getCallResult())) {
                failureCount++;
            }
        }

        DistServiceCallLogDO latest = calls.stream()
                .filter(call -> call.getCallTime() != null)
                .max(Comparator.comparing(DistServiceCallLogDO::getCallTime))
                .orElse(null);
        DistServiceCallLogSummaryRespVO summary = new DistServiceCallLogSummaryRespVO();
        summary.setCallCount(callCount);
        summary.setSuccessCount(successCount);
        summary.setFailureCount(failureCount);
        if (latest != null) {
            summary.setLastCallTime(latest.getCallTime());
            summary.setLastCallSystem(latest.getCallerSystem());
            summary.setLastCallResult(latest.getCallResult());
            summary.setRequestSummary(latest.getRequestSummary());
            summary.setResponseSummary(latest.getResponseSummary());
            summary.setErrorMessage(latest.getErrorMessage());
        }
        return summary;
    }
}
