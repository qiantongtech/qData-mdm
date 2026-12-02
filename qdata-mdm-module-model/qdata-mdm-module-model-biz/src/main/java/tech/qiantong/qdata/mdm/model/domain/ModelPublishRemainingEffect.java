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
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelVerificationStatus;
import com.alibaba.fastjson2.JSONObject;

/**
 * 失败及补偿后的已确认或未知物理效果，不写入成功物化结构。
 */
@Data
@NoArgsConstructor
public class ModelPublishRemainingEffect {

    /**
     * 关联SQL计划步骤
     */
    private Integer stepNo;

    /**
     * 受影响对象
     */
    private ModelSchemaObjectRef object;

    /**
     * 是否已确认实际效果，无法确认使用UNKNOWN
     */
    private ModelVerificationStatus verificationStatus;

    /**
     * 已读取的实际结构，读取失败时不可伪造为空对象
     */
    private JSONObject observedDefinition;

    /**
     * 残留或无法判定原因
     */
    private String reason;
}

