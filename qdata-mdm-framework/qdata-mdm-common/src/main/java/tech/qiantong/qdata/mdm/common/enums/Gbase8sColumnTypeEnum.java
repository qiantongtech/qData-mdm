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

package tech.qiantong.qdata.mdm.common.enums;

import lombok.Getter;
import tech.qiantong.qdata.mdm.common.database.utils.DatabaseUtil;

/**
 * GBase 8s（Informix 体系）数据库字段类型枚举（物理类型 → DM 逻辑类型）。
 *
 * <p>供反向导入（物理表 → 逻辑模型，DaDatasourceServiceImpl#getColumnsList）使用，
 * 与 ClickHouseColumnTypeEnum / DorisColumnTypeEnum 等结构一致。
 */
@Getter
public enum Gbase8sColumnTypeEnum {
    CHAR("CHAR", DmColumnTypeEnum.CHAR),
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR),
    LVARCHAR("LVARCHAR", DmColumnTypeEnum.TEXT),
    TEXT("TEXT", DmColumnTypeEnum.TEXT),
    CLOB("CLOB", DmColumnTypeEnum.TEXT),
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),
    INT("INT", DmColumnTypeEnum.INTEGER),
    SMALLINT("SMALLINT", DmColumnTypeEnum.INTEGER),
    SERIAL("SERIAL", DmColumnTypeEnum.INTEGER),
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),
    SERIAL8("SERIAL8", DmColumnTypeEnum.BIGINT),
    INT8("INT8", DmColumnTypeEnum.BIGINT),
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),
    SMALLFLOAT("SMALLFLOAT", DmColumnTypeEnum.FLOAT),
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),
    NUMERIC("NUMERIC", DmColumnTypeEnum.DECIMAL),
    MONEY("MONEY", DmColumnTypeEnum.DECIMAL),
    DATE("DATE", DmColumnTypeEnum.DATE),
    DATETIME("DATETIME", DmColumnTypeEnum.DATETIME),
    BYTE("BYTE", DmColumnTypeEnum.TEXT);

    private final String type;
    private final DmColumnTypeEnum dmType;

    Gbase8sColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    public static String convertToDmType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return type;
        }
        String gbaseType = DatabaseUtil.convertIfLowercase(type);
        gbaseType = gbaseType.replaceAll("\\(.*\\)", "").trim().toUpperCase();
        // 剥离 DATETIME 限定符（如 DATETIME YEAR TO SECOND → DATETIME）
        if (gbaseType.startsWith("DATETIME ")) {
            gbaseType = "DATETIME";
        }
        for (Gbase8sColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(gbaseType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return gbaseType;
    }
}
