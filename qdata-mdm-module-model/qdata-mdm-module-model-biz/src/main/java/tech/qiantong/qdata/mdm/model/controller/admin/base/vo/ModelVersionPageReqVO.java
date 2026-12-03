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

package tech.qiantong.qdata.mdm.model.controller.admin.base.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 主数据模型版本 Request VO 对象 MODEL_VERSION
 *
 * @author qdata
 * @date 2026-09-18
 */
@Schema(description = "主数据模型版本 Request VO")
@Data
public class ModelVersionPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "所属主数据模型ID，关联MODEL_BASE.ID；同一模型可以对应多个正式版本", example = "")
    private Long modelId;

    @Schema(description = "上一正式版本ID，关联MODEL_VERSION.ID；首次发布时为空", example = "")
    private Long baseVersionId;

    @Schema(description = "版本号", example = "")
    private String versionNo;

    @Schema(description = "发布时的模型业务说明快照", example = "")
    private String description;

    @Schema(description = "相对于上一版本的字段变更明细（JSON）")
    private String changeData;

    @Schema(description = "模型状态；0：草稿，1：已发布，2：修订中，3：已封存，4：已删除", example = "")
    private Long status;


}
