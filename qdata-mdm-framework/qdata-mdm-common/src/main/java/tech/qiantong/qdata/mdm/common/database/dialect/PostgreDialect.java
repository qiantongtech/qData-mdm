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

package tech.qiantong.qdata.mdm.common.database.dialect;

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.mdm.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.mdm.common.database.core.DbColumn;
import tech.qiantong.qdata.mdm.common.database.core.DbName;
import tech.qiantong.qdata.mdm.common.database.core.DbTable;
import tech.qiantong.qdata.mdm.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.mdm.common.utils.MessageUtils;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Postgre database dialect
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public class PostgreDialect extends AbstractDbDialect {

    // pg_get_expr 会将时间戳字面量还原为带完整类型名称的转换表达式。
    private static final String COLUMN_DEFAULT_SQL = "regexp_replace(pg_get_expr(d.adbin, d.adrelid), "
            + "'(::((timestamp|time) (with|without) time zone|[a-zA-Z0-9_]+( [a-zA-Z0-9_]+)?))+$', '') AS DATADEFAULT,";

    private static void appendDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(defaultExpression(dataType, defaultValue));
    }

    private static String defaultExpression(String dataType, String defaultValue) {
        String def = normalizeDefaultValue(defaultValue);
        if (StringUtils.isBlank(def)
                || isQuotedDefault(def)
                || isNumericDefault(def)
                || isKeywordOrFunctionDefault(def)) {
            return def;
        }
        if (isStringOrTemporalType(dataType)) {
            return "'" + DatabaseUtil.escapeSingleQuotes(def) + "'";
        }
        return def;
    }

    private static String normalizeDefaultValue(String defaultValue) {
        String def = defaultValue == null ? "" : defaultValue.trim();
        while (def.length() >= 2 && def.startsWith("(") && def.endsWith(")")) {
            def = def.substring(1, def.length() - 1).trim();
        }
        return def;
    }

    private static boolean isQuotedDefault(String defaultValue) {
        return defaultValue.length() >= 2 && defaultValue.startsWith("'") && defaultValue.endsWith("'");
    }

    private static boolean isNumericDefault(String defaultValue) {
        return defaultValue.matches("^-?\\d+(\\.\\d+)?$");
    }

    private static boolean isKeywordOrFunctionDefault(String defaultValue) {
        String def = defaultValue.trim().toUpperCase(Locale.ROOT);
        return "CURRENT_TIMESTAMP".equals(def)
                || "CURRENT_DATE".equals(def)
                || "CURRENT_TIME".equals(def)
                || "LOCALTIME".equals(def)
                || "LOCALTIMESTAMP".equals(def)
                || "NOW()".equals(def)
                || "UUID()".equals(def)
                || "NULL".equals(def)
                || "TRUE".equals(def)
                || "FALSE".equals(def)
                || (def.endsWith(")") && def.contains("("));
    }

    private static boolean isStringOrTemporalType(String dataType) {
        String type = dataType == null ? "" : dataType.trim().toUpperCase(Locale.ROOT);
        return type.contains("CHAR")
                || type.contains("TEXT")
                || type.contains("CLOB")
                || type.contains("STRING")
                || type.contains("DATE")
                || type.contains("TIME");
    }

    @Override
    public String getColumnType(DbColumn column) {
        return column == null ? null : column.getDataType();
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        String type = normalizeTypeName(column == null ? null : column.getDataType());
        switch (type) {
            case "CHAR":
            case "CHARACTER":
            case "BPCHAR":
                return toStandardColumn(column, "CHAR");
            case "VARCHAR":
            case "CHARACTER VARYING":
            case "CHAR VARYING":
            case "NAME":
                return toStandardColumn(column, "VARCHAR2");
            case "TEXT":
            case "XML":
                return toStandardColumn(column, "TEXT");
            case "INT2":
            case "INT4":
            case "INT8":
            case "SMALLINT":
            case "INT":
            case "INTEGER":
            case "BIGINT":
            case "SERIAL":
            case "SERIAL2":
            case "SERIAL4":
            case "SERIAL8":
            case "BIGSERIAL":
            case "SMALLSERIAL":
            case "NUMERIC":
            case "DECIMAL":
            case "MONEY":
                return toStandardColumn(column, "NUMBER");
            case "REAL":
            case "FLOAT4":
                return toStandardColumn(column, "FLOAT");
            case "DOUBLE PRECISION":
            case "FLOAT8":
                return toStandardColumn(column, "DOUBLE");
            case "BOOLEAN":
            case "BOOL":
                return toStandardColumn(column, "TINYINT");
            case "DATE":
                return toStandardColumn(column, "DATE");
            case "TIME":
            case "TIME WITHOUT TIME ZONE":
            case "TIME WITH TIME ZONE":
                return toStandardColumn(column, "TIMESTAMP");
            case "TIMESTAMP":
            case "TIMESTAMP WITHOUT TIME ZONE":
            case "TIMESTAMP WITH TIME ZONE":
            case "TIMESTAMPTZ":
                return toStandardColumn(column, "DATETIME");
            case "BYTEA":
                return toStandardColumn(column, "BLOB");
            case "JSON":
            case "JSONB":
                return toStandardColumn(column, "TEXT");
            case "UUID":
                return toStandardColumn(column, "VARCHAR2");
            default:
                return super.toStandardColumn(column);
        }
    }

    @Override
    public String columns(String dbName, String tableName) {
        return "SELECT a.attname AS COLNAME," +
                " CASE " +
                "        WHEN t.typname = 'int2' THEN 'SMALLINT' " +
                "        WHEN t.typname = 'int4' THEN 'INTEGER' " +
                "        WHEN t.typname = 'int8' THEN 'BIGINT' " +
                "        WHEN t.typname = 'float4' THEN 'REAL' " +
                "        WHEN t.typname = 'float8' THEN 'DOUBLE PRECISION' " +
                "        WHEN t.typname = 'varchar' THEN 'VARCHAR' " +
                "        WHEN t.typname = 'bpchar' THEN 'CHAR' " +
                "        WHEN t.typname = 'text' THEN 'TEXT' " +
                "        ELSE t.typname  " +
                "    END AS DATATYPE," +
                "COALESCE(isc.character_maximum_length, isc.numeric_precision, isc.datetime_precision, NULLIF(a.attlen, -1)) AS DATALENGTH, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_precision ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_scale WHEN t.typname IN ('float4', 'float8') THEN 0 ELSE NULL END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, a.attnum AS COLPOSITION, " +
                COLUMN_DEFAULT_SQL +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "LEFT JOIN information_schema.columns isc ON isc.table_schema = 'public' AND isc.table_name = c.relname AND isc.column_name = a.attname " +
                "WHERE (SELECT current_database()) =  '" + dbName + "'  " +
                "AND c.relname =  '" + tableName + "'  " +
                "AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname =  'public' ) " +
                "AND a.attnum > 0 " +  // 过滤掉系统隐藏列
                "ORDER BY a.attnum";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT a.attname AS COLNAME," +
                " CASE " +
                "        WHEN t.typname = 'int2' THEN 'SMALLINT' " +
                "        WHEN t.typname = 'int4' THEN 'INTEGER' " +
                "        WHEN t.typname = 'int8' THEN 'BIGINT' " +
                "        WHEN t.typname = 'float4' THEN 'REAL' " +
                "        WHEN t.typname = 'float8' THEN 'DOUBLE PRECISION' " +
                "        WHEN t.typname = 'varchar' THEN 'VARCHAR' " +
                "        WHEN t.typname = 'bpchar' THEN 'CHAR' " +
                "        WHEN t.typname = 'text' THEN 'TEXT' " +
                "        ELSE t.typname  " +
                "    END AS DATATYPE," +
                "COALESCE(isc.character_maximum_length, isc.numeric_precision, isc.datetime_precision, NULLIF(a.attlen, -1)) AS DATALENGTH, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_precision ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_scale WHEN t.typname IN ('float4', 'float8') THEN 0 ELSE NULL END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, a.attnum AS COLPOSITION, " +
                COLUMN_DEFAULT_SQL +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "LEFT JOIN information_schema.columns isc ON isc.table_schema = '" + dbQueryProperty.getSid() + "' AND isc.table_name = c.relname AND isc.column_name = a.attname " +
                "WHERE (SELECT current_database()) =  '" + dbQueryProperty.getDbName() + "'  " +
                "AND c.relname =  '" + tableName + "'  " +
                "AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname =  '" + dbQueryProperty.getSid() + "' ) " +
                "AND a.attnum > 0 " +  // 过滤掉系统隐藏列
                "ORDER BY a.attnum";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM pg_catalog.pg_tables WHERE schemaname = '" + dbQueryProperty.getSid() + "' AND tablename = '" + tableName + "';";
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        List<String> primaryKeys = new ArrayList<>();
        {
            StringBuilder sql = new StringBuilder();
            // Generate CREATE TABLE statement
            sql.append("CREATE TABLE ").append(fullTableName).append(" (\n");

            for (DbColumn column : dbColumnList) {
                String columnType = column.getDataType().toUpperCase();
                sql.append("  ").append(quoteIdentifier(column.getColName())).append(" ");

                // Convert data types to types supported by PostgreSQL
                switch (columnType) {
                    case "VARCHAR":
                    case "VARCHAR2": // PostgreSQL does not support VARCHAR2, mapping to VARCHAR
                        sql.append("VARCHAR");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength()).append(")");
                        }
                        break;
                    case "CHAR":
                        sql.append("CHAR");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength()).append(")");
                        }
                        break;
                    case "TEXT":
                        sql.append("TEXT");
                        break;
                    case "INT":
                    case "INTEGER":
                        sql.append("INTEGER");
                        break;
                    case "BIGINT":
                        sql.append("BIGINT");
                        break;
                    case "TINYINT":
                        sql.append("SMALLINT"); // PostgreSQL does not have TINYINT, use SMALLINT
                        break;
                    case "NUMERIC":
                    case "NUMBER":
                    case "DECIMAL":
                        sql.append("NUMERIC");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength());
                            if (StringUtils.isNotEmpty(column.getDataScale())) {
                                sql.append(", ").append(column.getDataScale());
                            }
                            sql.append(")");
                        }
                        break;
                    case "FLOAT":
                        sql.append("REAL"); // PostgreSQL single precision floating point numbers
                        break;
                    case "DOUBLE":
                        sql.append("DOUBLE PRECISION");
                        break;
                    case "DATE":
                        sql.append("DATE");
                        break;
                    case "DATETIME":
                    case "TIMESTAMP":
                        sql.append("TIMESTAMP");
                        break;
                    case "TIME":
                        sql.append("TIME");
                        break;
                    default:
                        sql.append(columnType); // Handle unknown types by default
                        break;
                }

                // Check if required
                sql.append(identityColumnClause(column));
                if (!column.getNullable()) {
                    sql.append(" NOT NULL");
                }

                // Default value handling
                if (StringUtils.isNotEmpty(column.getDataDefault())) {
                    appendDefaultClause(sql, columnType, column.getDataDefault());
                }

                // Add the field to the primary key list, if it is a primary key
                if (column.getColKey()) {
                    primaryKeys.add(column.getColName());
                }

                sql.append(",\n");
            }

            // Remove final comma and newline
            sql.setLength(sql.length() - 2);
            sql.append("\n");

            // Add primary key constraints
            if (!primaryKeys.isEmpty()) {
                sql.append(", PRIMARY KEY (");
                for (String pk : primaryKeys) {
                    sql.append(quoteIdentifier(pk)).append(", ");
                }
                sql.setLength(sql.length() - 2); // Remove final comma and space
                sql.append(")");
            }

            sql.append("\n)\n");
            sqlList.add(sql.toString());
        }

        // Add table notes
        if (StringUtils.isNotEmpty(tableComment)) {
            StringBuilder sql = new StringBuilder();
            sql.append("COMMENT ON TABLE ").append(fullTableName).append(" IS '").append(DatabaseUtil.escapeSingleQuotes(tableComment)).append("'\n");
            sqlList.add(sql.toString());
        }

        // Add field notes
        for (DbColumn column : dbColumnList) {
            if (StringUtils.isNotEmpty(column.getColComment())) {
                StringBuilder sql = new StringBuilder();
                sql.append("COMMENT ON COLUMN ").append(fullTableName).append(".")
                        .append(quoteIdentifier(column.getColName())).append(" IS '")
                        .append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'\n");
                sqlList.add(sql.toString());
            }
        }

        return sqlList;
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return null;
    }

    @Override
    public String tables(String dbName) {
        return "SELECT " +
                "    c.relname AS TABLENAME, " +
                "    d.description AS TABLECOMMENT " +
                "FROM " +
                "    pg_class c " +
                " LEFT JOIN " +
                "    pg_description d ON c.oid = d.objoid AND d.objsubid = 0 " +
                "WHERE " +
                "    c.relkind = 'r' " +
                "    AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = 'public') " +
                "    AND (SELECT current_database()) = '" + dbName + "' " +
                "ORDER BY " +
                "    c.relname;";
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return "SELECT " +
                "    c.relname AS TABLENAME, " +
                "    d.description AS TABLECOMMENT " +
                "FROM " +
                "    pg_class c " +
                " LEFT JOIN " +
                "    pg_description d ON c.oid = d.objoid AND d.objsubid = 0 " +
                "WHERE " +
                "    c.relkind = 'r' " +
                "    AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = '" + dbQueryProperty.getSid() + "') " +
                "    AND (SELECT current_database()) = '" + dbQueryProperty.getDbName() + "' " +
                "ORDER BY " +
                "    c.relname;";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        // If no fields are passed in, * will be used by default to query all fields.
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + tableName;
        }

        // Get all field names based on the passed in DbColumn list, separated by commas
        String fields = columns.stream()
                .map(DbColumn::getColName)
                .collect(Collectors.joining(", "));

        // Construct the final SQL query statement
        return "SELECT " + fields + " FROM " + dbQueryProperty.getSid() + "." + tableName;
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if(StringUtils.isNotEmpty(dbQueryProperty.getSid())){
            return dbQueryProperty.getSid() + "." + tableName;
        }

        return  " public." + tableName;
    }

    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        StringBuilder sqlBuilder = new StringBuilder(originalSql);
        sqlBuilder.append(" LIMIT ").append(count).append(" offset ").append(offset);
        return sqlBuilder.toString();
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT ( pg_database_size ( pg_database.datname ) / 1024 / 1024 ) AS used_size_mb FROM pg_database WHERE datname = '" + dbName + "'";
    }

    @Override
    public String getDbName() {
        return "SELECT current_database()";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level =  dbName == null ? 1 : dbName.getLevel()+1;

        if (level == 1) {
            // First request, list all databases
            return "SELECT datname AS DBNAME, 1 AS LVL, 2 AS TOTALLEVELS " +
                    "FROM pg_database " +
                    "WHERE datistemplate = false " +
                    "ORDER BY datname";
        } else if (level == 2) {
            // The second request lists all schemas under the specified database.
            // Note: You must connect to the database before executing
            return "SELECT nspname AS DBNAME, 2 AS LVL, 2 AS TOTALLEVELS " +
                    "FROM pg_namespace " +
                    "WHERE nspname NOT IN ('pg_catalog','information_schema','pg_toast') " +
                    "ORDER BY nspname";
        }

        throw new UnsupportedOperationException(MessageUtils.messageWithFallback(
                "sys.error.database.postgresql.level.unsupported", "PostgreSQL supports only level=1~2"));
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        return null;
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            entity.setColName(rs.getString("COLNAME"));
            entity.setDataType(rs.getString("DATATYPE"));
            entity.setDataLength(rs.getString("DATALENGTH"));
            entity.setDataPrecision(rs.getString("DATAPRECISION"));
            if (rs.getString("DATAPRECISION") != null) {
                entity.setDataLength(rs.getString("DATAPRECISION"));
            }
            entity.setDataScale(rs.getString("DATASCALE"));
            entity.setColKey("t".equals(rs.getString("COLKEY")));
            entity.setNullable("t".equals(rs.getString("NULLABLE")));
            entity.setColPosition(rs.getInt("COLPOSITION"));
            entity.setDataDefault(rs.getString("DATADEFAULT"));
            entity.setColComment(rs.getString("COLCOMMENT"));
            return entity;
        };
    }

    @Override
    public RowMapper<DbTable> tableMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbTable entity = new DbTable();
            entity.setTableName(rs.getString("TABLENAME"));
            entity.setTableComment(rs.getString("TABLECOMMENT"));
            return entity;
        };
    }

    @Override
    public String getFlinkCDCSQL(DbQueryProperty property, String flinkTableName, String tableName, String tableFieldName) {
        String sql = "CREATE TABLE ${flinkTableName} (${tableFieldName}) " +
                "WITH ( 'connector' = 'postgres-cdc'," +
                "'hostname' = '${host}' ," +
                "'port' = '${port}' ," +
                "'username' = '${username}' ," +
                "'password' = '${password}'," +
                "'database-name' = '${dbName}' ," +
                "'schema-name' = '${sid}' ," +
                "'table-name' = '${tableName}' ," +
                "'slot.name' = 'flink'," +
                "'decoding.plugin.name' = 'pgoutput'," +
                "'scan.startup.mode' = 'initial' ," +
                "'scan.incremental.snapshot.enabled' = 'true'," +
                "'debezium.snapshot.mode'='initial'" +
                ")";
        sql = StringUtils
                .replace(sql, "${flinkTableName}", flinkTableName)
                .replace("${tableName}", tableName)
                .replace("${host}", property.getHost())
                .replace("${tableFieldName}", tableFieldName)
                .replace("${port}", String.valueOf(property.getPort()))
                .replace("${sid}", property.getSid())
                .replace("${dbName}", property.getDbName())
                .replace("${username}", property.getUsername())
                .replace("${password}", property.getPassword());
        return sql;
    }

    @Override
    public String getFlinkSQL(DbQueryProperty property, String flinkTableName, String tableName, String tableFieldName) {
        String sql = "CREATE TABLE ${flinkTableName} (${tableFieldName}) " +
                "WITH ( 'connector' = 'jdbc'," +
                "'url' = 'jdbc:postgresql://${host}:${port}/${dbName}?stringtype=unspecified'," +
                "'table-name' = '${dbName}.${sid}.${tableName}'," +
                "'username' = '${username}'," +
                "'password' = '${password}')";

        sql = StringUtils
                .replace(sql, "${flinkTableName}", flinkTableName)
                .replace("${tableName}", tableName)
                .replace("${host}", property.getHost())
                .replace("${tableFieldName}", tableFieldName)
                .replace("${port}", String.valueOf(property.getPort()))
                .replace("${dbName}", property.getDbName())
                .replace("${sid}", property.getSid())
                .replace("${username}", property.getUsername())
                .replace("${password}", property.getPassword());
        return sql;
    }

    @Override
    public String getSchemaName(DbQueryProperty property) {
        return property.getSid();
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteIdentifier(property.getSid()) + "." + quoteIdentifier(tableName);
    }

    @Override
    public String getFlinkSinkSQL(DbQueryProperty property, JSONObject config, String flinkTableName, String tableName, String tableFieldName) {
        String sql = "CREATE TABLE ${flinkTableName} (${tableFieldName}) " +
                "WITH ( 'connector' = 'jdbc'," +
                "'url' = 'jdbc:postgresql://${host}:${port}/${dbName}?stringtype=unspecified'," +
                "'table-name' = '${dbName}.${sid}.${tableName}'," +
                "'username' = '${username}'," +
                "'password' = '${password}'," +
                "'sink.buffer-flush.max-rows' = '${batchSize}'," +
                "'sink.buffer-flush.interval' = '1s'" +
                ")";

        sql = StringUtils
                .replace(sql, "${flinkTableName}", flinkTableName)
                .replace("${tableName}", tableName)
                .replace("${host}", property.getHost())
                .replace("${tableFieldName}", tableFieldName)
                .replace("${port}", String.valueOf(property.getPort()))
                .replace("${dbName}", property.getDbName())
                .replace("${username}", property.getUsername())
                .replace("${password}", property.getPassword())
                .replace("${batchSize}", String.valueOf(config.getIntValue("batchSize",100)));
        return sql;
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "COMMENT ON TABLE " + fullTableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
    }

    // ... existing code ...
    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "ALTER TABLE " + fullTableName + " DROP COLUMN " + quoteIdentifier(colName);
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT ").append(quoteIdentifier("PK_" + tableName + "_" + column.getColName()));
            sql.append(" PRIMARY KEY (").append(quoteIdentifier(column.getColName())).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ALTER COLUMN ");
            sql.append(quoteIdentifier(column.getColName())).append(" TYPE ");

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "CHAR":
                    sql.append("CHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "TEXT":
                    sql.append("TEXT");
                    break;
                case "INT":
                case "INTEGER":
                    sql.append("INTEGER");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "NUMERIC":
                case "NUMBER":
                case "DECIMAL":
                    sql.append("NUMERIC");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("REAL");
                    break;
                case "DOUBLE":
                    sql.append("DOUBLE PRECISION");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                case "TIMESTAMP":
                    sql.append("TIMESTAMP");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            sqlList.add(sql.toString());

            if (!column.getNullable()) {
                sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quoteIdentifier(column.getColName()) + " SET NOT NULL");
            } else {
                sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quoteIdentifier(column.getColName()) + " DROP NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quoteIdentifier(column.getColName())
                        + " SET DEFAULT " + defaultExpression(column.getDataType(), column.getDataDefault()));
            } else {
                sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quoteIdentifier(column.getColName()) + " DROP DEFAULT");
            }
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + quoteIdentifier(column.getColName())
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }

        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD COLUMN ");
            sql.append(quoteIdentifier(column.getColName())).append(" ");

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "CHAR":
                    sql.append("CHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "TEXT":
                    sql.append("TEXT");
                    break;
                case "INT":
                case "INTEGER":
                    sql.append("INTEGER");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "NUMERIC":
                case "NUMBER":
                case "DECIMAL":
                    sql.append("NUMERIC");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("REAL");
                    break;
                case "DOUBLE":
                    sql.append("DOUBLE PRECISION");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                case "TIMESTAMP":
                    sql.append("TIMESTAMP");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            sql.append(identityColumnClause(column));

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendDefaultClause(sql, columnType, column.getDataDefault());
            }

            sqlList.add(sql.toString());

            sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT ").append(quoteIdentifier("PK_" + tableName + "_" + column.getColName()));
            sql.append(" PRIMARY KEY (").append(quoteIdentifier(column.getColName())).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD COLUMN ");
            sql.append(quoteIdentifier(column.getColName())).append(" ");

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "CHAR":
                    sql.append("CHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "TEXT":
                    sql.append("TEXT");
                    break;
                case "INT":
                case "INTEGER":
                    sql.append("INTEGER");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "NUMERIC":
                case "NUMBER":
                case "DECIMAL":
                    sql.append("NUMERIC");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("REAL");
                    break;
                case "DOUBLE":
                    sql.append("DOUBLE PRECISION");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                case "TIMESTAMP":
                    sql.append("TIMESTAMP");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            sql.append(identityColumnClause(column));

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendDefaultClause(sql, columnType, column.getDataDefault());
            }

            sqlList.add(sql.toString());
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + quoteIdentifier(column.getColName())
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }

        return sqlList;
    }

    @Override
    public String castToText(String expression) {
        return "CAST(" + expression + " AS TEXT)";
    }

    @Override
    protected String identityColumnClause() { return " GENERATED BY DEFAULT AS IDENTITY"; }

    @Override
    public java.util.Map<String, Boolean> readIdentityColumns(java.sql.Connection connection,
            String schemaName, String tableName) throws java.sql.SQLException {
        // openGauss等兼容驱动可能将GENERATED IDENTITY的isAutoIncrement返回为false。
        String sql = "SELECT a.attname FROM pg_catalog.pg_attribute a "
                + "JOIN pg_catalog.pg_class c ON c.oid=a.attrelid "
                + "JOIN pg_catalog.pg_namespace n ON n.oid=c.relnamespace "
                + "WHERE n.nspname=COALESCE(?,current_schema()) AND c.relname=? AND a.attidentity IN ('a','d')";
        java.util.Map<String, Boolean> columns = new java.util.LinkedHashMap<>();
        try (java.sql.PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(30);
            statement.setString(1, schemaName == null || schemaName.trim().isEmpty() ? null : schemaName);
            statement.setString(2, tableName);
            try (java.sql.ResultSet rows = statement.executeQuery()) {
                while (rows.next()) columns.put(rows.getString(1), true);
            }
        }
        return columns;
    }
}
