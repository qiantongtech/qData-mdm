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
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelVerificationType;
import com.alibaba.fastjson2.JSONObject;

/**
 * SQL前后及补偿核验的声明式条件；正向条件由校验服务解释，不能把读取异常当成条件满足。
 */
@Data
@NoArgsConstructor
public class ModelVerificationCondition {

    /**
     * 本步骤内稳定条件标识
     */
    private String conditionKey;

    /**
     * 核验条件类型
     */
    private ModelVerificationType type;

    /**
     * 被核验的稳定对象
     */
    private ModelSchemaObjectRef object;

    /**
     * 规范化预期结构或数据条件参数，不存任意可执行脚本
     */
    private JSONObject expected = new JSONObject();

    /**
     * 最近一次核验结果
     */
    private ModelVerificationStatus status = ModelVerificationStatus.PENDING;

    /**
     * 未满足或无法核验的原因
     */
    private String failureReason;
}

