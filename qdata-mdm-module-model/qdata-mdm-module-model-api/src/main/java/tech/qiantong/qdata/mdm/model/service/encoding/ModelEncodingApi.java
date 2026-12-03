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

package tech.qiantong.qdata.mdm.model.service.encoding;

import tech.qiantong.qdata.mdm.model.encoding.dto.ModelEncodingGenerateReqDTO;
import tech.qiantong.qdata.mdm.model.encoding.dto.ModelEncodingGenerateRespDTO;

/**
 * 其他模块只需依赖model-api并注入本接口。
 */
public interface ModelEncodingApi {
    /**
     * 按已发布方案正式分配一条编码，独立事务提交后返回；外层事务回滚、业务删除均不回收号码。
     *
     * @param request 方案版本、使用模型及按配置值匹配的业务字段和参考映射值
     * @return 完整编码及本次各流水段分配的数字值
     */
    ModelEncodingGenerateRespDTO generate(ModelEncodingGenerateReqDTO request);

}
