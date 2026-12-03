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

package tech.qiantong.qdata.mdm.model.convert.base;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelBasePageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelBaseRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelBaseSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelBaseDO;

/**
 * 主数据模型基本信息 Convert
 *
 * @author qdata
 * @date 2026-09-18
 */
@Mapper
public interface ModelBaseConvert {
    ModelBaseConvert INSTANCE = Mappers.getMapper(ModelBaseConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param modelBasePageReqVO 请求参数
     * @return ModelBaseDO
     */
     ModelBaseDO convertToDO(ModelBasePageReqVO modelBasePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param modelBaseSaveReqVO 保存请求参数
     * @return ModelBaseDO
     */
     ModelBaseDO convertToDO(ModelBaseSaveReqVO modelBaseSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param modelBaseDO 实体对象
     * @return ModelBaseRespVO
     */
     ModelBaseRespVO convertToRespVO(ModelBaseDO modelBaseDO);

    /**
     * DOList 转换为 RespVOList
     * @param modelBaseDOList 实体对象列表
     * @return List<ModelBaseRespVO>
     */
     List<ModelBaseRespVO> convertToRespVOList(List<ModelBaseDO> modelBaseDOList);
}
