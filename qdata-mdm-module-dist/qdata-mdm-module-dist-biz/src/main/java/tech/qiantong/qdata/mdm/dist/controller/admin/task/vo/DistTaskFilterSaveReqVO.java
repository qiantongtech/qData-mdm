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

package tech.qiantong.qdata.mdm.dist.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

/**
 * 分发任务过滤条件 创建/修改 Request VO DIST_TASK_FILTER
 *
 * @author qdata
 * @date 2026-10-13
 */
@Schema(description = "分发任务过滤条件 Response VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DistTaskFilterSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "分发任务ID", example = "")
    private Long taskId;

    @Schema(description = "主数据模型字段ID", example = "")
    private Long modelColumnId;

    @Schema(description = "条件运算符：EQ、NE、CONTAINS、NOT_CONTAINS、GT、GE、LT、LE、IS_NULL、IS_NOT_NULL", example = "")
    @Size(max = 512, message = "条件运算符：EQ、NE、CONTAINS、NOT_CONTAINS、GT、GE、LT、LE、IS_NULL、IS_NOT_NULL长度不能超过512个字符")
    private String operator;

    @Schema(description = "筛选比较值，按模型字段类型解析；IS_NULL、IS_NOT_NULL时为空", example = "")
    @Size(max = 512, message = "筛选比较值，按模型字段类型解析；IS_NULL、IS_NOT_NULL时为空长度不能超过512个字符")
    private String filterValue;

    @Schema(description = "条件展示及执行顺序；多个条件固定使用AND连接", example = "")
    private Long sortOrder;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
