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

package tech.qiantong.qdata.mdm.quality.enums.task;

/**
 * 整改任务及问题项状态常量，取值与数据库字段保持一致。
 */
public final class QualityIssueTaskConstants {

    public static final String APPROVAL_BIZ_TYPE = "QUALITY_ISSUE_TASK_APPROVAL";
    public static final String TASK_STATUS_REJECTED = "6";

    /** 整改任务状态：待审批、审批中、已完成、已取消、处理中、已驳回。 */
    public static final String TASK_STATUS_PENDING_APPROVAL = "1";
    public static final String TASK_STATUS_IN_APPROVAL = "2";
    public static final String TASK_STATUS_COMPLETED = "3";
    public static final String TASK_STATUS_CANCELLED = "4";
    public static final String TASK_STATUS_RECTIFYING = "5";

    /** 整改问题项状态：待整改、整改中、已整改。 */
    public static final String INFO_STATUS_PENDING = "1";
    public static final String INFO_STATUS_PROCESSING = "2";
    public static final String INFO_STATUS_COMPLETED = "3";

    /** 整改说明最大长度。 */
    public static final int NOTE_MAX_LENGTH = 512;

    //整改任务状态
    public static final String ENABLED_STATUS = "1";

    private QualityIssueTaskConstants() {
    }
}
