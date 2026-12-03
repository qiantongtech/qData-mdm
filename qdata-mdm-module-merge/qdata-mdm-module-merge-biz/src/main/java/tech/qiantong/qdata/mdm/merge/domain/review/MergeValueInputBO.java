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

package tech.qiantong.qdata.mdm.merge.domain.review;

import lombok.Data;

/**
 * 一个来源版本提供的字段值及生存规则判定依据。
 *
 * @author chentangwen
 */
@Data
public class MergeValueInputBO {

    /** 来源字段值。 */
    private String value;

    /** 来源固定版本编号。 */
    private Long versionId;

    /** 来源系统编码。 */
    private String systemCode;

    /** 来源系统名称。 */
    private String systemName;

    /** 来源可信度。 */
    private int trust;

    /** 接收时间毫秒值，未配置时为 0。 */
    private long receiveTime;
}
