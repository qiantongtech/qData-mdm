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

package tech.qiantong.qdata.mdm.flow.flyflow.approval;

import cc.flyflow.biz.bizprocess.BizProcessInfo;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;

/**
 * flyflow 业务审批模型 → qData 审批模型
 *
 * @author qdata
 */
final class FlyflowApprovalConverter {

    private FlyflowApprovalConverter() {
    }

    static ApprovalRespDTO toDTO(BizProcessInfo info) {
        if (info == null) {
            return null;
        }
        ApprovalRespDTO dto = new ApprovalRespDTO();
        dto.setApprovalId(info.getLinkId());
        dto.setBizType(info.getBizType());
        dto.setBizId(info.getBizId());
        dto.setProcessInstanceId(info.getProcessInstanceId());
        dto.setStatus(ApprovalStatusEnum.valueOf(info.getStatus().name()));
        dto.setStarterUserId(info.getStarterUserId());
        dto.setStartTime(info.getStartTime());
        dto.setEndTime(info.getEndTime());
        dto.setNotifyAttempt(info.getNotifyAttempt());
        return dto;
    }
}
