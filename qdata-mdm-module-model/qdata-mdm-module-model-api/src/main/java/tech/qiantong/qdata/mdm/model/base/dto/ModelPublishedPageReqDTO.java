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

package tech.qiantong.qdata.mdm.model.base.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 已发布主模型的查询条件，名称等条件按成功发布时的内容判断。
 * 页码必须大于0，每页条数为-1时查询全部匹配记录，其他情况必须大于0。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ModelPublishedPageReqDTO extends PageParam {
    /**
     * 主模型ID，精确匹配。
     */
    private Long id;
    /**
     * 成功发布的模型编码，包含匹配。
     */
    private String code;
    /**
     * 成功发布的模型名称，包含匹配。
     */
    private String name;
    /**
     * 成功发布时的模型说明，包含匹配。
     */
    private String description;
    /**
     * 成功发布时所属主数据域。
     */
    private Long projectId;
    /**
     * 成功发布时所属目录。
     */
    private Long layerId;
    /**
     * 成功发布时的模型类型。
     */
    private String type;
    /**
     * 成功发布的版本ID，不是正在编辑的版本ID。
     */
    private Long versionId;

}
