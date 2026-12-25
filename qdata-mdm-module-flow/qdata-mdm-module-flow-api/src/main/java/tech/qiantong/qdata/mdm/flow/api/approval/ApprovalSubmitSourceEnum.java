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

package tech.qiantong.qdata.mdm.flow.api.approval;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 审批实例提交来源
 *
 * @author qdata
 */
@Getter
@RequiredArgsConstructor
public enum ApprovalSubmitSourceEnum {

    MANUAL("MANUAL", "自主审批"),
    SYSTEM("SYSTEM", "系统提交");

    private final String code;
    private final String label;

    /**
     * 根据编码获取提交来源
     *
     * @param code 提交来源编码
     * @return 提交来源，缺少来源或无法识别时按自主审批处理
     */
    public static ApprovalSubmitSourceEnum getByCode(String code) {
        return SYSTEM.code.equals(code) ? SYSTEM : MANUAL;
    }
}
