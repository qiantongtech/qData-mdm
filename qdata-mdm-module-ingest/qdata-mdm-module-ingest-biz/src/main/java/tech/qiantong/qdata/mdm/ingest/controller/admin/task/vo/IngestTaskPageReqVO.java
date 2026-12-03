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
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 接入任务分页查询请求对象。
 *
 * @author chentangwen
 */
@Data
public class IngestTaskPageReqVO extends PageParam {

    /**
     * 任务查询关键词，模糊匹配任务名称或编码。
     */
    private String keyword;

    /**
     * 任务名称，支持模糊匹配。
     */
    private String name;

    /**
     * 任务编码，支持模糊匹配。
     */
    private String code;

    /**
     * 来源系统 ID。
     */
    private Long sourceId;

    /**
     * 目标模型 ID。
     */
    private Long modelId;

    /**
     * 接入类型：DATABASE 表示数据库，FILE 表示文件，API 表示接口。
     */
    private String type;

    /**
     * 任务启停状态：0 表示停用，1 表示启用。
     */
    private String status;
}
