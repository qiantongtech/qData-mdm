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

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

/**
 * 主数据源配置文件
 * @author qdata
 */
@Slf4j
@Component
public class MasterDataSourceConfig {

    /** datasource.type 合法取值(mapper 的数据库方言 <choose> 分支按这些匹配;缺失或配错会导致生成的 SQL 残缺)。 */
    private static final List<String> KNOWN_TYPES = Arrays.asList("dm8", "mysql", "kingbase8", "gbase8s", "oracle", "postgresql");

    private static String databaseType;

    @Value("${datasource.type:}")
    public void setDatabaseType(String databaseType) {
        MasterDataSourceConfig.databaseType = databaseType;
    }

    public static String getDatabaseType() {
        return databaseType;
    }

    @PostConstruct
    public void validateDatabaseType() {
        if (databaseType == null || databaseType.trim().isEmpty()) {
            log.error("datasource.type 未配置!mapper 的数据库方言 <choose> 分支将全部不匹配 → 生成的 SQL 残缺/报错。请配置为 {} 之一", KNOWN_TYPES);
        } else if (!KNOWN_TYPES.contains(databaseType.trim().toLowerCase())) {
            log.warn("datasource.type={} 不在已知取值 {} 内,部分 mapper 方言分支可能不匹配", databaseType, KNOWN_TYPES);
        }
    }
}
