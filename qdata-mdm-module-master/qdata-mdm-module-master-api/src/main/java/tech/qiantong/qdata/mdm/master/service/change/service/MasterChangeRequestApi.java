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

package tech.qiantong.qdata.mdm.master.service.change.service;

import tech.qiantong.qdata.mdm.master.change.dto.MasterChangeRequestSubmitReqDTO;
import tech.qiantong.qdata.mdm.master.change.dto.MasterChangeRequestSubmitRespDTO;

import java.util.Map;

/**
 * 其他模块只需依赖master-api，提交最终业务字段值即可创建主数据申请。
 */
public interface MasterChangeRequestApi {

    /**
     * 按当前发布版本只读预检新增字段，不占用自动编码或创建申请。返回可由用户修正的字段错误。
     */
    Map<String, String> validateCreateValues(Long instanceId, Map<String, String> values);

    /**
     * 复用单条新增、修改申请流程，创建已通过申请并交由执行器异步生效。
     *
     * @param request 物化实例、操作、申请人和最终字段值；来源默认MERGE
     * @return 已提交的申请信息；校验或保存失败抛出业务异常
     */
    MasterChangeRequestSubmitRespDTO submit(MasterChangeRequestSubmitReqDTO request);
}
