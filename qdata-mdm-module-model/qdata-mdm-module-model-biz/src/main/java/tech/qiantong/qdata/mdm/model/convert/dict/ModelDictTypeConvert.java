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

package tech.qiantong.qdata.mdm.model.convert.dict;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.model.controller.admin.dict.vo.ModelDictTypePageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.dict.vo.ModelDictTypeRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.dict.vo.ModelDictTypeSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.dict.ModelDictTypeDO;

/**
 * 参考数据 Convert
 *
 * @author qdata
 * @date 2026-09-16
 */
@Mapper
public interface ModelDictTypeConvert {
    ModelDictTypeConvert INSTANCE = Mappers.getMapper(ModelDictTypeConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param modelDictTypePageReqVO 请求参数
     * @return ModelDictTypeDO
     */
     ModelDictTypeDO convertToDO(ModelDictTypePageReqVO modelDictTypePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param modelDictTypeSaveReqVO 保存请求参数
     * @return ModelDictTypeDO
     */
     ModelDictTypeDO convertToDO(ModelDictTypeSaveReqVO modelDictTypeSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param modelDictTypeDO 实体对象
     * @return ModelDictTypeRespVO
     */
     ModelDictTypeRespVO convertToRespVO(ModelDictTypeDO modelDictTypeDO);

    /**
     * DOList 转换为 RespVOList
     * @param modelDictTypeDOList 实体对象列表
     * @return List<ModelDictTypeRespVO>
     */
     List<ModelDictTypeRespVO> convertToRespVOList(List<ModelDictTypeDO> modelDictTypeDOList);
}
