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

package tech.qiantong.qdata.mdm.merge.approval;

import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.merge.service.manage.IMergeManageService;

import javax.annotation.Resource;

/** 将合并结果的流程结束通知交给合并管理事务处理。 */
@Component
public class MergeResultApprovalHandler implements ApprovalHandler {
    public static final String BIZ_TYPE = "MERGE_RESULT_APPROVAL";

    @Resource
    private IMergeManageService mergeManageService;

    @Override
    public String bizType() {
        return BIZ_TYPE;
    }

    @Override
    public String bizName() {
        return "合并结果审批";
    }

    @Override
    public void onApproved(ApprovalRespDTO approval) {
        mergeManageService.finishApproval(approval);
    }

    @Override
    public void onRejected(ApprovalRespDTO approval) {
        mergeManageService.finishApproval(approval);
    }

    @Override
    public void onCancelled(ApprovalRespDTO approval) {
        mergeManageService.finishApproval(approval);
    }
}
