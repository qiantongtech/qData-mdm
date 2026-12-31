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

package tech.qiantong.qdata.mdm.model.approval;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.model.service.base.IModelBaseService;

/**
 * 修改、发布和停用分别绑定流程，共用模型定义的审批详情和事务处理。
 */
@Configuration(proxyBeanMethods = false)
public class ModelApprovalConfiguration {
    private final IModelBaseService models;

    /**
     * 延迟获取模型服务，避免注册审批处理器时提前初始化依赖工作流的业务服务。
     */
    public ModelApprovalConfiguration(@Lazy IModelBaseService models) {
        this.models = models;
    }

    /**
     * 注册已发布模型的修改审批。
     */
    @Bean
    ApprovalHandler modelUpdateApprovalHandler() {
        return handler(ModelApprovalType.UPDATE);
    }

    /**
     * 注册模型发布审批，实际物化由通过回调触发。
     */
    @Bean
    ApprovalHandler modelPublishApprovalHandler() {
        return handler(ModelApprovalType.PUBLISH);
    }

    /**
     * 注册已发布模型的停用审批。
     */
    @Bean
    ApprovalHandler modelDisableApprovalHandler() {
        return handler(ModelApprovalType.DISABLE);
    }

    /**
     * 按业务类型注册独立处理器，详情统一路由到 MODEL_BASE。
     * 通过、驳回和撤销均交给模型服务在事务内核对实例并处理终态。
     */
    private ApprovalHandler handler(ModelApprovalType type) {
        return new ApprovalHandler() {
            /**
             * 区分修改、发布和停用，工作流按此标识查找各自绑定的流程。
             */
            @Override
            public String bizType() {
                return type.getBizType();
            }

            /**
             * 审批配置中展示的模型操作名称。
             */
            @Override
            public String bizName() {
                return type.getBizName();
            }

            /**
             * 三种模型操作共用详情组件，具体内容由快照中的业务类型决定。
             */
            @Override
            public String detailType() {
                return "MODEL_BASE";
            }

            /**
             * 通过后核对送审版本并执行对应操作，重复通知不重复生效。
             */
            @Override
            public void onApproved(ApprovalRespDTO approval) {
                models.finishApproval(approval);
            }

            /**
             * 驳回只登记审批结果，不将申请中的变更写入模型。
             */
            @Override
            public void onRejected(ApprovalRespDTO approval) {
                models.finishApproval(approval);
            }

            /**
             * 撤销只结束对应实例的申请，迟到的回调不能影响重新提交的申请。
             */
            @Override
            public void onCancelled(ApprovalRespDTO approval) {
                models.finishApproval(approval);
            }
        };
    }
}
