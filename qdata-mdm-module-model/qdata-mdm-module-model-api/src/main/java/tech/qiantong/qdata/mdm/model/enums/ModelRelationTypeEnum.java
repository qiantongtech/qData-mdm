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
 * 模型关系图的查询类型枚举。
 *
 * @author qdata
 */
@Getter
@AllArgsConstructor
public enum ModelRelationTypeEnum {

    /** 主模型和子模型之间的关系。 */
    CHILD("CHILD", "主子关系"),
    /** 通过关联字段或分类字段引用其他模型的关系。 */
    REFERENCE("REFERENCE", "引用关系");

    /** 接口传递的字符串值。 */
    private final String value;

    /** 中文名称。 */
    private final String name;

    /** 根据字符串找对应的类型，忽略大小写；没传值或找不到时返回 null。 */
    public static ModelRelationTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (ModelRelationTypeEnum type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}
