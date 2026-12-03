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

package tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import java.util.List;

/**
 * 来源系统分页查询请求对象，封装关键词、责任人及业务引用等筛选条件。
 *
 * @author chentangwen
 * @date 2026-09-15
 */
@Schema(description = "来源系统分页查询 Request VO")
@Data
public class IngestSourcePageReqVO extends PageParam {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 综合查询关键词，模糊匹配来源系统名称、编码、描述或关联数据库连接名称。
     */
    @Schema(description = "关键词，匹配名称/编码/描述/数据库连接名称")
    private String keyword;

    /**
     * 来源系统名称，支持模糊匹配。
     */
    @Schema(description = "来源系统名称")
    private String name;

    /**
     * 来源系统编码，支持模糊匹配。
     */
    @Schema(description = "来源系统编码")
    private String code;

    /**
     * 责任人查询关键词，匹配用户昵称、账号或手机号。
     */
    @Schema(description = "责任人")
    private String responsiblePerson;

    /**
     * 服务端根据责任人关键词解析的用户 ID 列表，用于构造查询条件。
     */
    @Schema(hidden = true)
    private List<Long> responsibleUserIds;

    /**
     * 关联数据库连接名称，支持模糊匹配。
     */
    @Schema(description = "数据库连接名称")
    private String datasourceName;

    /**
     * 接入任务引用筛选：used 表示已引用，free 表示未引用；未指定时不按引用情况筛选。
     */
    @Schema(description = "业务引用：used/free")
    private String refFilter;
}
