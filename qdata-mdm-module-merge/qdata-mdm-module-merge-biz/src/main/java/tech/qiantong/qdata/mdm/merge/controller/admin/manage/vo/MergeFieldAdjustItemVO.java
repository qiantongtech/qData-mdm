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

package tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 单字段调整
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
public class MergeFieldAdjustItemVO {
    @NotNull(message = "字段不能为空")
    private Long fieldId;
    private String finalValue;
    private String valueSourceType;
    private Long sourceVersionId;
    /** 是否由用户明确选择系统推荐项；为空时兼容旧调用，按最终值判断。 */
    private Boolean systemRecommended;
    private String adjustReason;
}
