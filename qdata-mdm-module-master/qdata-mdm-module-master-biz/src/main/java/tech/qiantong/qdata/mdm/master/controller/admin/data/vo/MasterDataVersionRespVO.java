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

package tech.qiantong.qdata.mdm.master.controller.admin.data.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 单条主数据的正式版本列表响应；不包含 MASTER_DATA_VERSION.SNAPSHOT_DATA 大字段。
 */
@Data
public class MasterDataVersionRespVO {
    /** 字符串传输 BIGINT，避免 JavaScript 丢失精度。 */
    private String id;
    private String versionNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date generateTime;
    private String generateType;
    private String changeType;
    private String operatorName;
    private String requestNo;
    /** 当前版本标志：数据库字符值 0 否、1 是。 */
    private String currentFlag;
}
