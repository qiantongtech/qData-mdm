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

package tech.qiantong.qdata.mdm.dist.controller.admin.target.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 分发目标系统 Request VO 对象 DIST_TARGET_SYSTEM
 *
 * @author zhangyanyan
 * @date 2026-10-10
 */
@Schema(description = "分发目标系统 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DistTargetSystemPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "目标系统编码", example = "")
    private String code;

    @Schema(description = "目标系统名称", example = "")
    private String name;

    @Schema(description = "目标系统类型：ERP、SRM、CRM、OTHER", example = "")
    private String type;

    @Schema(description = "目标系统联系人姓名", example = "")
    private String contactName;

    @Schema(description = "目标系统联系人信息", example = "")
    private String contactInfo;

    @Schema(description = "状态：1、启用、2、停用", example = "")
    private String status;

    @Schema(description = "目标系统用途及业务说明", example = "")
    private String description;




}
