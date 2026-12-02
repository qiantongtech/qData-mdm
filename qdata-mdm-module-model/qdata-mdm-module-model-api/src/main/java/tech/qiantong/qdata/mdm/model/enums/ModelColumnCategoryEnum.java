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
 * 模型字段分类枚举。
 *
 * @author qdata
 */
@Getter
@AllArgsConstructor
public enum ModelColumnCategoryEnum {

    /** 平台预置的字段，例如主数据 ID、创建时间。 */
    SYSTEM("SYSTEM", "系统预置字段"),
    /** 用户添加的普通字段，例如客户名称、信用等级。 */
    BUSINESS("BUSINESS", "普通业务字段"),
    /** 用来关联其他模型的字段。 */
    RELATION("RELATION", "普通关联字段"),
    /** 用来关联分类模型的字段。 */
    CLASS("CLASS", "分类模型关联字段");

    /** 数据库存储值。 */
    private final String value;

    /** 中文名称。 */
    private final String name;

    /** 根据字符串找对应的分类，忽略大小写；没传值或找不到时返回 null。 */
    public static ModelColumnCategoryEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (ModelColumnCategoryEnum type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}
