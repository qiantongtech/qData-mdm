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

import java.util.Map;
import lombok.Data;

/**
 * 接入任务 API 请求及响应读取配置对象。
 *
 * @author chentangwen
 */
@Data
public class IngestTaskApiConfigVO {

    /**
     * HTTP 或 HTTPS 地址，可携带接口固定查询参数。
     */
    private String url;

    /**
     * 请求方法，支持 GET 和 POST。
     */
    private String httpMethod;

    /**
     * 自定义请求头，例如接口鉴权所需的头信息。
     */
    private Map<String, String> headerConfig;

    /**
     * GET 时追加为查询参数，POST 时作为 JSON 请求体。
     */
    private Map<String, Object> paramConfig;

    /**
     * 响应解析路径和分页规则；未配置时按单次请求读取根数组。
     */
    private IngestApiReadConfigVO readConfig;
}
