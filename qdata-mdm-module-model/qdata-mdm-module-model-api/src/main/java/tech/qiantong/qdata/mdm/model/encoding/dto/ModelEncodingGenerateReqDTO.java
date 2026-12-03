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

package tech.qiantong.qdata.mdm.model.encoding.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 自动编码输入。每个业务字段/参考映射规则段必须提供一条参数，按配置值匹配而非数组顺序。
 */
@Data
public class ModelEncodingGenerateReqDTO {
    /**
     * 已发布编码方案版本ID。
     */
    private Long encodingVersionId;
    /**
     * 使用模型ID，同一方案在不同模型下独立计数。
     */
    private Long modelId;
    /**
     * 每个业务字段规则段一条输入，按configValue匹配配置。
     */
    private List<FieldValue> businessFields = new ArrayList<>();
    /**
     * 每个参考映射规则段一条输入，configValue为参考数据类型ID字符串。
     */
    private List<FieldValue> referenceMappings = new ArrayList<>();

    /** 单个动态规则段的输入，按配置值匹配；同名配置重复时，每个规则段仍需提供一条值。 */
    @Data
    public static class FieldValue {
        /**
         * 规则段fixedValue：业务字段参数名，或参考数据类型ID的字符串。
         */
        private String configValue;
        /**
         * 调用方从相应业务字段取得的实际值，参考映射同样直接使用此值。
         */
        private String value;
    }
}
