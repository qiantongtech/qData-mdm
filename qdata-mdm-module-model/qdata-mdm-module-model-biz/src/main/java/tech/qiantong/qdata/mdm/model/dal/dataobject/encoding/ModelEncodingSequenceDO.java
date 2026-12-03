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

package tech.qiantong.qdata.mdm.model.dal.dataobject.encoding;

import lombok.Data;

/**
 * 不允许逻辑删除或随方案版本删除的已分配流水状态。
 */
@Data
public class ModelEncodingSequenceDO {
    /**
     * 编码方案主体ID
     */
    private Long encodingId;
    /**
     * 使用模型ID
     */
    private Long modelId;
    /**
     * 流水规则段排序位置，与方案、模型和周期共同标识流水；跨版本应保持位置稳定。
     */
    private Long sortOrder;
    /**
     * 计数周期标识：NONE、DAY:yyyyMMdd、MONTH:yyyyMM或YEAR:yyyy，历史周期记录保留。
     */
    private String periodKey;
    /**
     * 当前周期最后一次正式分配的数字值，不含补零
     */
    private Long currentValue;
    /**
     * 最后一次分配时使用的编码方案版本ID
     */
    private Long encodingVersionId;
    /**
     * 最后一次分配时使用的流水规则段ID
     */
    private Long itemId;
    /**
     * 最后分配时规则的完整JSON快照，保留位数、起始值、步长、补位及重置配置。
     */
    private String configSnapshot;
}
