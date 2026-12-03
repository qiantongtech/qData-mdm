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

package tech.qiantong.qdata.mdm.master.data.dto;

import lombok.Data;

import java.io.Serializable;

/** 一个参考数据项在指定模型字段中的正式数据使用条数。 */
@Data
public class MasterDictUsageRespDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long modelId;
    /** 本次读取到的成功模型版本；模型配置读取失败时为空。 */
    private Long modelVersionId;
    private Long fieldId;
    private Long dictTypeId;
    /** 保留调用方传入的原始编码。 */
    private String itemCode;
    /** 未删除正式记录的条数，包含生效、冻结、失效和归档状态；查询失败时返回0。 */
    private Long usageCount;
}
