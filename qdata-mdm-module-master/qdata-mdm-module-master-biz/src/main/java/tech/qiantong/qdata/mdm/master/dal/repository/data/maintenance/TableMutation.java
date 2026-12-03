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

package tech.qiantong.qdata.mdm.master.dal.repository.data.maintenance;

import lombok.Value;
import tech.qiantong.qdata.mdm.common.database.sql.SqlTemplate.Operation;
import java.util.Map;

/** 已发布子表及其参数化维护操作，与主表共用一个连接提交。 */
@Value
public class TableMutation {
    String tableName;
    Operation operation;
    boolean generatedId;
    boolean bindMainRecordId;
    Map<String, Object> result;

    public TableMutation(String tableName, Operation operation) {
        this(tableName, operation, false, false, null);
    }

    private TableMutation(String tableName, Operation operation, boolean generatedId,
            boolean bindMainRecordId, Map<String, Object> result) {
        this.tableName = tableName;
        this.operation = operation;
        this.generatedId = generatedId;
        this.bindMainRecordId = bindMainRecordId;
        this.result = result;
    }

    public static TableMutation generatedInsert(String tableName, Operation operation,
            boolean bindMainRecordId, Map<String, Object> result) {
        return new TableMutation(tableName, operation, true, bindMainRecordId, result);
    }
}
