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

package tech.qiantong.qdata.mdm.system.api.flowMyBusiness.service;

import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.system.api.flowMyBusiness.dto.SystemFlowMyBusinessReqDTO;
import tech.qiantong.qdata.mdm.system.api.flowMyBusiness.dto.SystemFlowMyBusinessRespDTO;

import java.util.List;

public interface SysFlowMyBusinessService {

    /**
     * 创建审批记录
     *
     * @param flowMyBusinessReqDTO 审批记录信息
     * @return 审批记录编号
     */
    Long createSysFlowMyBusiness(SystemFlowMyBusinessReqDTO flowMyBusinessReqDTO);

    /**
     * 更新审批记录
     *
     * @param updateReqVO 审批记录信息
     */
    int updateSysFlowMyBusiness(SystemFlowMyBusinessReqDTO updateReqVO);

    /**
     * 分页查询服务申请记录
     *
     * @param updateReqVO 查询服务申请记录
     */
    PageResult<SystemFlowMyBusinessRespDTO> listPage(SystemFlowMyBusinessReqDTO updateReqVO);

    /**
     * 查询服务申请记录
     *
     * @param updateReqVO 查询服务申请记录条件
     */
    List<SystemFlowMyBusinessRespDTO> list(SystemFlowMyBusinessReqDTO updateReqVO);

    /**
     * 删除数据
     *
     * @param updateReqVO 删除条件
     */
    int removeFlowMyBusiness(SystemFlowMyBusinessReqDTO updateReqVO);
}
