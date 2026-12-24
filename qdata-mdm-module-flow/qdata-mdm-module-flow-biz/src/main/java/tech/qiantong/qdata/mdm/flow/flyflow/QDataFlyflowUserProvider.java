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

package tech.qiantong.qdata.mdm.flow.flyflow;

import cc.flyflow.biz.spi.FlyflowUserProvider;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.common.utils.SecurityUtils;

/**
 * 工作流（flyflow）的当前登录用户：直接取 qData 的登录态（Spring Security + JWT），
 * 工作流不再有独立的登录与 token。
 *
 * @author qdata
 */
@Component
public class QDataFlyflowUserProvider implements FlyflowUserProvider {

    @Override
    public String getCurrentUserId() {
        try {
            return String.valueOf(SecurityUtils.getUserId());
        } catch (Exception e) {
            // 未登录：交由 flyflow 返回登录失效
            return null;
        }
    }
}
