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
import cc.flyflow.biz.bizprocess.BizProcessListener;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler;
import tech.qiantong.qdata.mdm.flow.service.approval.ApprovalHandlerRegistry;
import tech.qiantong.qdata.mdm.flow.service.approval.IApprovalBindService;

import javax.annotation.Resource;

/**
 * flyflow 审批结束回调 → qData 的 {@link ApprovalHandler}。
 * 注册为通配监听器（bizType = "*"），所有业务类型都经由这里按 bizType 分发；
 * 找不到处理器时抛异常，由 flyflow 按策略重试（如处理器所在模块尚未部署）。
 *
 * @author qdata
 */
@Component
public class FlyflowApprovalDispatcher implements BizProcessListener {

    @Resource
    private ApprovalHandlerRegistry handlerRegistry;

    @Resource
    private IApprovalBindService approvalBindService;

    @Override
    public String bizType() {
        return ANY_BIZ_TYPE;
    }

    @Override
    public void onApproved(BizProcessInfo info) {
        ApprovalHandler handler = handler(info);
        if (handler != null) {
            handler.onApproved(FlyflowApprovalConverter.toDTO(info));
        }
    }

    @Override
    public void onRejected(BizProcessInfo info) {
        ApprovalHandler handler = handler(info);
        if (handler != null) {
            handler.onRejected(FlyflowApprovalConverter.toDTO(info));
        }
    }

    @Override
    public void onCancelled(BizProcessInfo info) {
        ApprovalHandler handler = handler(info);
        if (handler != null) {
            handler.onCancelled(FlyflowApprovalConverter.toDTO(info));
        }
    }

    /**
     * @return 业务类型的审批处理器；页面维护的自定义业务类型没有处理器，返回 null，审批结果由业务方通过 ApprovalApi 查询
     */
    private ApprovalHandler handler(BizProcessInfo info) {
        ApprovalHandler handler = handlerRegistry.get(info.getBizType());
        if (handler == null && !approvalBindService.isCustomBizType(info.getBizType())) {
            throw new IllegalStateException("业务类型 [" + info.getBizType() + "] 未注册 ApprovalHandler");
        }
        return handler;
    }
}
