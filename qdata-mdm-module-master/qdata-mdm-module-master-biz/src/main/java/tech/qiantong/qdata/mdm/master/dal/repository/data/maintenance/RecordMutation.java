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
import java.util.List;
import java.util.Map;

/** 一条已校验记录的写入内容；整批由同一目标连接提交。 */
@Value
public class RecordMutation {
    boolean insert;
    Long requestItemId;
    Long recordId;
    Map<String, Object> values;
    String expectedStatus;
    String resultData;
    List<TableMutation> children;

    public RecordMutation(boolean insert, Long requestItemId, Long recordId, Map<String, Object> values,
            String expectedStatus, String resultData, List<TableMutation> children) {
        this.insert = insert;
        this.requestItemId = requestItemId;
        this.recordId = recordId;
        this.values = values;
        this.expectedStatus = expectedStatus;
        this.resultData = resultData;
        this.children = children;
    }

    public RecordMutation(Long requestItemId, Long recordId, Map<String, Object> values,
            String expectedStatus, String resultData, List<TableMutation> children) {
        this(false, requestItemId, recordId, values, expectedStatus, resultData, children);
    }

    public static RecordMutation insert(Long requestItemId, Long recordId, Map<String, Object> values,
            String resultData, List<TableMutation> children) {
        return new RecordMutation(true, requestItemId, recordId, values, null, resultData, children);
    }
}
