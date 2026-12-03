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

package tech.qiantong.qdata.mdm.dist.controller.admin.service.vo;

import lombok.Data;

import java.util.Date;

/**
 * 数据服务调用统计 Response VO 对象 DIST_SERVICE_CALL_LOG
 *
 * @author chentangwen
 * @date 2026-10-22
 */
@Data
public class DistServiceCallLogSummaryRespVO {
    /**
     * 近七天调用次数
     */
    private Long callCount;
    /**
     * 近七天成功次数
     */
    private Long successCount;
    /**
     * 近七天失败次数
     */
    private Long failureCount;
    /**
     * 历史最近调用时间
     */
    private Date lastCallTime;
    /**
     * 最近调用的系统名称
     */
    private String lastCallSystem;
    /**
     * 最近调用结果
     */
    private String lastCallResult;
    /**
     * 最近调用的脱敏请求摘要
     */
    private String requestSummary;
    /**
     * 最近调用的脱敏响应摘要
     */
    private String responseSummary;
    /**
     * 最近调用异常信息
     */
    private String errorMessage;
}
