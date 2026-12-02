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

package tech.qiantong.qdata.mdm.master.controller.admin.change.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 单条主数据已生效变更列表响应项；不包含业务快照大字段。
 */
@Data
public class MasterChangeRespVO {

    /** 字符串传输 BIGINT，避免 JavaScript 丢失精度。 */
    private String id;

    /** 变更时间。 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changeTime;

    /** 变更类型。 */
    private String type;

    /** 变更来源。 */
    private String source;

    /** 操作人名称。 */
    private String operatorName;

    /** 变更前版本号。 */
    private String beforeVersionNo;

    /** 变更后版本号。 */
    private String afterVersionNo;

    /** 关联申请编号。 */
    private String requestNo;

    /** 变更原因。 */
    private String changeReason;
}
