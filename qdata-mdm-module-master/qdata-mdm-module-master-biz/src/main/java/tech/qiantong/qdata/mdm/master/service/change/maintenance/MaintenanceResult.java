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

package tech.qiantong.qdata.mdm.master.service.change.maintenance;

import lombok.Value;
import java.util.LinkedHashMap;
import java.util.Map;

/** 权威库已确认成功的结果，供统一保存变更、版本及申请结果。 */
@Value
public class MaintenanceResult {
    Long recordId;
    Map<String, Object> before;
    Map<String, Object> after;
    String beforeStatus;
    String afterStatus;

    public MaintenanceResult(Long recordId, Map<String, ?> before, Map<String, ?> after,
            String beforeStatus, String afterStatus) {
        this.recordId = recordId;
        this.before = new LinkedHashMap<>(before);
        this.after = new LinkedHashMap<>(after);
        this.beforeStatus = beforeStatus;
        this.afterStatus = afterStatus;
    }

    public MaintenanceResult withRecordId(Long generatedRecordId) {
        return new MaintenanceResult(generatedRecordId, before, after, beforeStatus, afterStatus);
    }
}
