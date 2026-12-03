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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;
import tech.qiantong.qdata.mdm.dist.enums.service.DistServiceConstants;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;

/**
 * 数据服务启停参数，审计信息由后端填充。
 *
 * @author chentangwen
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "数据服务状态修改参数")
public class DistServiceStatusReqVO extends BaseEntity {
    @NotNull(message = "数据服务ID不能为空")
    @Positive(message = "数据服务ID必须为正数")
    @Schema(description = "数据服务ID")
    private Long id;

    @NotBlank(message = "服务状态不能为空")
    @Pattern(regexp = DistServiceConstants.STATUS_REGEX, message = "服务状态只能为0（停用）或1（启用）")
    @Schema(description = "服务状态：0停用、1启用")
    private String status;
}
