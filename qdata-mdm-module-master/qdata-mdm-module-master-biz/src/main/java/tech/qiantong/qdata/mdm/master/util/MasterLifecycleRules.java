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

package tech.qiantong.qdata.mdm.master.util;

/** 权威主数据的单条生命周期转换规则。 */
public final class MasterLifecycleRules {
    private MasterLifecycleRules() {
    }

    public static boolean isAction(String action) {
        return "FREEZE".equals(action) || "UNFREEZE".equals(action)
                || "INVALIDATE".equals(action) || "RECOVER".equals(action)
                || "ARCHIVE".equals(action);
    }

    public static String target(String action, String currentStatus) {
        if ("1".equals(currentStatus)) {
            if ("FREEZE".equals(action)) return "2";
            if ("INVALIDATE".equals(action)) return "3";
        }
        if ("2".equals(currentStatus)) {
            if ("UNFREEZE".equals(action)) return "1";
            if ("INVALIDATE".equals(action)) return "3";
        }
        if ("3".equals(currentStatus)) {
            if ("RECOVER".equals(action)) return "1";
            if ("ARCHIVE".equals(action)) return "4";
        }
        return null;
    }

    public static String actionLabel(String action) {
        if ("FREEZE".equals(action)) return "冻结";
        if ("UNFREEZE".equals(action)) return "解冻";
        if ("INVALIDATE".equals(action)) return "失效";
        if ("RECOVER".equals(action)) return "恢复";
        if ("ARCHIVE".equals(action)) return "归档";
        return null;
    }
}
