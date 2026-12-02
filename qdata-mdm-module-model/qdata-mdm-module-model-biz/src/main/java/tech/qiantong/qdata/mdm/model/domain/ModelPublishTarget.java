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

package tech.qiantong.qdata.mdm.model.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发布目标的非敏感描述；恢复须用数据源ID重新解析可信连接并核验指纹。
 */
@Data
@NoArgsConstructor
public class ModelPublishTarget {

    /**
     * 平台数据源ID；不在此保存URL、用户名、密码或连接对象
     */
    private Long datasourceId;

    /**
     * 目标连接的身份摘要（指纹）；用来发现数据源ID没变、实际却换了数据库的情况
     */
    private String connectionFingerprint;

    /**
     * 供common方言选择的数据库类型标识
     */
    private String databaseType;

    /**
     * 实际目标数据库版本，供能力校验使用
     */
    private String databaseVersion;

    /**
     * 本次连接的数据库名快照，仅存在JSON，不增加数据库列
     */
    private String databaseName;

    /**
     * 目标Schema快照，空值表示连接默认Schema
     */
    private String schemaName;
}

