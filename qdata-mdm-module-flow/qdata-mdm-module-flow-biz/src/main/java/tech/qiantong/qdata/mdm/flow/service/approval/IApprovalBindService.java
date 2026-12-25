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

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalBizTypeRespVO;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalConfigSaveReqVO;
import tech.qiantong.qdata.mdm.flow.dal.dataobject.approval.ApprovalBindDO;

import java.util.List;

/**
 * 业务审批绑定 Service：维护“业务类型 → 审批流程”
 *
 * @author qdata
 */
public interface IApprovalBindService extends IService<ApprovalBindDO> {

    /**
     * @return 业务类型绑定的流程唯一标识，未绑定返回 null
     */
    String getFlowUniqueId(String bizType);

    /**
     * 所有业务类型（内置 + 自定义）及其绑定情况
     */
    List<ApprovalBizTypeRespVO> listBizTypes();

    /**
     * 绑定（覆盖）业务类型的审批流程
     */
    void bind(String bizType, String flowUniqueId);

    /**
     * 仅解除流程绑定：内置业务类型删除其绑定记录，自定义业务类型保留、清空审批流程
     */
    void unbind(List<Long> ids);

    /**
     * @return 业务类型是否存在自定义配置（未注册审批处理器，但在审批配置中维护）
     */
    boolean isCustomBizType(String bizType);

    /**
     * @return 业务名称：内置业务类型取审批处理器的名称，自定义业务类型取配置的名称
     */
    String getBizName(String bizType);

    /**
     * 新增自定义业务类型
     */
    void createConfig(ApprovalConfigSaveReqVO req);

    /**
     * 修改业务类型的配置：内置业务类型只能修改审批流程和备注
     */
    void updateConfig(ApprovalConfigSaveReqVO req);

    /**
     * 删除配置：自定义业务类型整条删除；内置业务类型清除其流程绑定与备注
     */
    void removeConfigs(List<Long> ids);
}
