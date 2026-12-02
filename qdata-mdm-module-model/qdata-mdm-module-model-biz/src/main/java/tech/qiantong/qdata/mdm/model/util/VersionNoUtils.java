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

package tech.qiantong.qdata.mdm.model.util;

import java.math.BigDecimal;

/** 统一生成和比较模型、编码方案使用的 V主版本.次版本号。 */
public final class VersionNoUtils {

    private VersionNoUtils() {
    }

    /** 返回初始版本或当前版本的下一个版本，统一使用 V1.0、V1.1 规则。 */
    public static String next(String currentVersion) {
        BigDecimal current = parse(currentVersion);
        if (current == null) return "V1.0";
        int major = current.intValue();
        int minor = current.subtract(BigDecimal.valueOf(major)).movePointRight(1).intValue();
        if (minor >= 9) {
            major++;
            minor = 0;
        } else {
            minor++;
        }
        return "V" + major + "." + minor;
    }

    /** 将版本号转换为可比较数值；无法识别的历史格式按空值处理。 */
    public static BigDecimal parse(String version) {
        if (version == null || version.trim().isEmpty()) return null;
        String value = version.trim();
        if (value.startsWith("V") || value.startsWith("v")) value = value.substring(1);
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
