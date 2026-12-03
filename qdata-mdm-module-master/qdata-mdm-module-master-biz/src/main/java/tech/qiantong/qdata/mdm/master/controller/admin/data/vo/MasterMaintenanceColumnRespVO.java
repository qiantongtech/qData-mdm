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

package tech.qiantong.qdata.mdm.master.controller.admin.data.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/** 成功发布的维护字段规则，供主表和子表共用。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MasterMaintenanceColumnRespVO extends MasterColumnRespVO {
    private String columnCategory;
    private String encodingMode;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long dictTypeId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long relatedModelId;
    private String relatedCode;
    private String displayCode;
    private String nodeRule;
    private String displayMode;
    private List<ReferenceOption> referenceOptions = new ArrayList<>();

    @Data
    public static class ReferenceOption {
        private String value;
        private String label;
    }
}
