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

package tech.qiantong.qdata.mdm.flow.service.approval;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 可供绑定的审批流程目录（由工作流适配层实现，配置页面只依赖本接口）
 *
 * @author qdata
 */
public interface ApprovalFlowCatalog {

    /**
     * 已发布且启用的流程
     */
    List<FlowOption> listFlows();

    /**
     * @return 流程，不存在或已停用返回 null
     */
    FlowOption getFlow(String flowUniqueId);

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    class FlowOption {
        /** 流程唯一标识 */
        private String flowUniqueId;
        /** 流程名称 */
        private String flowName;
        /** 流程分组 */
        private String groupName;
    }
}
