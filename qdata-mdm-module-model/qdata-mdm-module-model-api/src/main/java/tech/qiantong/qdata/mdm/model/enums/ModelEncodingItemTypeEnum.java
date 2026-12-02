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

package tech.qiantong.qdata.mdm.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 编码方案规则段类型枚举。
 *
 * @author qdata
 */
@Getter
@AllArgsConstructor
public enum ModelEncodingItemTypeEnum {

    FIXED_TEXT("FIXED_TEXT", "固定内容"),
    BUSINESS_FIELD("BUSINESS_FIELD", "业务字段"),
    REFERENCE_MAPPING("REFERENCE_MAPPING", "参照映射"),
    DATETIME("DATETIME", "日期时间"),
    SERIAL_NUMBER("SERIAL_NUMBER", "流水号");

    /**
     * 数据库存储值。
     */
    private final String value;

    /**
     * 中文名称。
     */
    private final String name;

    public static ModelEncodingItemTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (ModelEncodingItemTypeEnum type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}
