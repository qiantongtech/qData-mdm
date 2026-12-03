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

package tech.qiantong.qdata.mdm.common.database.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DbColumn {

    /**
     * Table name
     */
    private String tableName;

    /**
     * List
     */
    private String colName;

    /**
     * Data type
     */
    private String dataType;

    /** JDBC 元数据类型，用于来源表筛选和参数绑定。 */
    private Integer jdbcType;

    /**
     * Data length
     */
    private String dataLength;

    /**
     * Data accuracy
     */
    private String dataPrecision;

    /**
     * Data decimal places
     */
    private String dataScale;

    /**
     * Whether the primary key is true is the primary key false is not the primary key
     */
    private Boolean colKey;

    /**
     * 是否为数据库自增列；null/false保持普通列行为。
     */
    private Boolean identityFlag;

    /**
     * Whether empty is allowed true, empty is allowed, false is not allowed to be empty
     */
    private Boolean nullable;

    /**
     * Column number
     */
    private Integer colPosition;

    /**
     * Column default value
     */
    private String dataDefault;

    /**
     * Column comments
     */
    private String colComment;
    /** 兼容增加自增属性之前的全参构造器。 */
    public DbColumn(String tableName, String colName, String dataType, Integer jdbcType, String dataLength,
                    String dataPrecision, String dataScale, Boolean colKey, Boolean nullable,
                    Integer colPosition, String dataDefault, String colComment) {
        this(tableName, colName, dataType, jdbcType, dataLength, dataPrecision, dataScale,
                colKey, null, nullable, colPosition, dataDefault, colComment);
    }
}
