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

package tech.qiantong.qdata.mdm.system.convert.flowMyBusiness;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.system.controller.admin.flowMyBusiness.vo.SystemFlowMyBusinessPageReqVO;
import tech.qiantong.qdata.mdm.system.controller.admin.flowMyBusiness.vo.SystemFlowMyBusinessRespVO;
import tech.qiantong.qdata.mdm.system.controller.admin.flowMyBusiness.vo.SystemFlowMyBusinessSaveReqVO;
import tech.qiantong.qdata.mdm.system.dal.dataobject.flowMyBusiness.SystemFlowMyBusinessDO;

/**
 * 审批记录 Convert
 *
 * @author qdata
 * @date 2025-04-25
 */
@Mapper
public interface SystemFlowMyBusinessConvert {
    SystemFlowMyBusinessConvert INSTANCE = Mappers.getMapper(SystemFlowMyBusinessConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param systemFlowMyBusinessPageReqVO 请求参数
     * @return SystemFlowMyBusinessDO
     */
     SystemFlowMyBusinessDO convertToDO(SystemFlowMyBusinessPageReqVO systemFlowMyBusinessPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param systemFlowMyBusinessSaveReqVO 保存请求参数
     * @return SystemFlowMyBusinessDO
     */
     SystemFlowMyBusinessDO convertToDO(SystemFlowMyBusinessSaveReqVO systemFlowMyBusinessSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param systemFlowMyBusinessDO 实体对象
     * @return SystemFlowMyBusinessRespVO
     */
     SystemFlowMyBusinessRespVO convertToRespVO(SystemFlowMyBusinessDO systemFlowMyBusinessDO);

    /**
     * DOList 转换为 RespVOList
     * @param systemFlowMyBusinessDOList 实体对象列表
     * @return List<SystemFlowMyBusinessRespVO>
     */
     List<SystemFlowMyBusinessRespVO> convertToRespVOList(List<SystemFlowMyBusinessDO> systemFlowMyBusinessDOList);
}
