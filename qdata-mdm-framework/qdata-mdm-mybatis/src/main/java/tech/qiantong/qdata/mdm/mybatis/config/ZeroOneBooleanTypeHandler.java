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

package tech.qiantong.qdata.mdm.mybatis.config;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.springframework.stereotype.Component;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 把 Java Boolean 与数据库 varchar(1) 的 '0'/'1' 互转。
 * <p>
 * 背景：GBase 8s（Informix）JDBC 在 PreparedStatement 上对 Boolean 参数会绑定成字符串 "true"/"false"
 * （4/5 字符），写入 varchar(1) 的标志列（valid_flag/del_flag 等）会报"值的长度超过了列的长度"。
 * MySQL JDBC 则绑成 0/1，无此问题。
 * <p>
 * 解法：全局覆盖 Boolean 的 TypeHandler，写库时统一绑 '0'/'1' 字符串，读库时 '1'→true、'0'→false。
 * 对 MySQL 同样兼容（写入 '0'/'1' 与原行为一致）。
 */
@MappedTypes(Boolean.class)
@Component
public class ZeroOneBooleanTypeHandler extends BaseTypeHandler<Boolean> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Boolean parameter, JdbcType jdbcType) throws SQLException {
        // 真 BOOLEAN/BIT 列按布尔绑定(避免写字符串到原生布尔列报错);其余(varchar(1) 标志位等)绑 '0'/'1' 字符串
        if (jdbcType == JdbcType.BOOLEAN || jdbcType == JdbcType.BIT) {
            ps.setBoolean(i, Boolean.TRUE.equals(parameter));
        } else {
            ps.setString(i, Boolean.TRUE.equals(parameter) ? "1" : "0");
        }
    }

    @Override
    public Boolean getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    @Override
    public Boolean getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    @Override
    public Boolean getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    private Boolean parse(String v) {
        if (v == null) {
            return null;
        }
        v = v.trim();
        if (v.isEmpty()) {
            return null;
        }
        // 兼容 '1'/'true'/'t'/'Y' → true
        return "1".equals(v) || "true".equalsIgnoreCase(v) || "t".equalsIgnoreCase(v) || "y".equalsIgnoreCase(v);
    }
}
