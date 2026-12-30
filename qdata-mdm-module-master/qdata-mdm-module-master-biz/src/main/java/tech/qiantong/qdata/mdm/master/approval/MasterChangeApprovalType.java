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

package tech.qiantong.qdata.mdm.master.approval;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MasterChangeApprovalType {
    CREATE("CREATE", "MASTER_DATA_CREATE", "权威主数据新增审批"),
    UPDATE("UPDATE", "MASTER_DATA_UPDATE", "权威主数据单条修改审批"),
    BATCH_UPDATE("BATCH_UPDATE", "MASTER_DATA_BATCH_UPDATE", "权威主数据批量修改审批"),
    BATCH_IMPORT("BATCH_IMPORT", "MASTER_DATA_BATCH_IMPORT", "权威主数据批量导入审批"),
    STATUS_CHANGE("STATUS_CHANGE", "MASTER_DATA_STATUS_CHANGE", "权威主数据状态变更审批");

    private final String changeType;
    private final String bizType;
    private final String bizName;

    public boolean usesDraft() {
        return this == CREATE || this == UPDATE;
    }

    public static MasterChangeApprovalType forRequest(String changeType, String changeSource) {
        return "MANUAL".equals(changeSource) ? forChangeType(changeType) : null;
    }

    static MasterChangeApprovalType forChangeType(String changeType) {
        for (MasterChangeApprovalType type : values()) {
            if (type.changeType.equals(changeType)) return type;
        }
        return null;
    }
}
