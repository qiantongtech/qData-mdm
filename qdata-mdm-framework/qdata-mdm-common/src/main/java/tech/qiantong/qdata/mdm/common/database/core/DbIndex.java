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

package tech.qiantong.qdata.mdm.common.database.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 数据库中的实际索引或主键定义，不包含模型业务配置。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DbIndex {

    /**
     * 数据库实际名称；驱动未提供主键名称时可以为空。
     */
    private String indexName;

    /**
     * 是否为主键，不能把普通唯一索引当作主键。
     */
    private Boolean primaryKey;

    /**
     * 是否唯一，主键也属于唯一。
     */
    private Boolean unique;

    /**
     * 按数据库中的先后顺序保存索引列。
     */
    private List<String> columnNames;
}
