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

package tech.qiantong.qdata.mdm.master.approval;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;

@Configuration(proxyBeanMethods = false)
public class MasterChangeApprovalConfiguration {
    private final MasterChangeApprovalService approvals;

    public MasterChangeApprovalConfiguration(@Lazy MasterChangeApprovalService approvals) {
        this.approvals = approvals;
    }

    @Bean
    ApprovalHandler masterCreateApprovalHandler() {
        return handler(MasterChangeApprovalType.CREATE);
    }

    @Bean
    ApprovalHandler masterUpdateApprovalHandler() {
        return handler(MasterChangeApprovalType.UPDATE);
    }

    @Bean
    ApprovalHandler masterBatchUpdateApprovalHandler() {
        return handler(MasterChangeApprovalType.BATCH_UPDATE);
    }

    @Bean
    ApprovalHandler masterBatchImportApprovalHandler() {
        return handler(MasterChangeApprovalType.BATCH_IMPORT);
    }

    @Bean
    ApprovalHandler masterStatusApprovalHandler() {
        return handler(MasterChangeApprovalType.STATUS_CHANGE);
    }

    private ApprovalHandler handler(MasterChangeApprovalType type) {
        return new ApprovalHandler() {
            @Override
            public String bizType() {
                return type.getBizType();
            }

            @Override
            public String bizName() {
                return type.getBizName();
            }

            @Override
            public String detailType() {
                return "MASTER_CHANGE";
            }

            @Override
            public void onApproved(ApprovalRespDTO approval) {
                approvals.finish(type, approval);
            }

            @Override
            public void onRejected(ApprovalRespDTO approval) {
                approvals.finish(type, approval);
            }

            @Override
            public void onCancelled(ApprovalRespDTO approval) {
                approvals.finish(type, approval);
            }
        };
    }
}
