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

package tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo;

import lombok.Data;

/**
 * 接入任务数据库来源配置对象，支持来源对象选择及增量读取配置。
 *
 * @author chentangwen
 */
@Data
public class IngestTaskDbConfigVO {

    /**
     * 来源数据库连接 ID。
     */
    private Long datasourceId;

    /**
     * 来源对象所属的数据库模式。
     */
    private String sourceSchema;

    /**
     * 待采集的来源表或视图名称。
     */
    private String sourceObject;

    /**
     * 增量读取字段，增量模式下用于确定读取位置。
     */
    private String incrementField;

    /**
     * 首次增量读取的起始值，后续执行位置由服务端维护。
     */
    private String initialIncrementValue;
}
