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

package tech.qiantong.qdata.mdm.model.convert.encoding;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingItemPageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingItemRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingItemSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.encoding.ModelEncodingItemDO;

import java.util.List;

/**
 * 编码方案规则段 Convert
 *
 * @author qdata
 * @date 2026-09-17
 */
@Mapper
public interface ModelEncodingItemConvert {
    ModelEncodingItemConvert INSTANCE = Mappers.getMapper(ModelEncodingItemConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param modelEncodingItemPageReqVO 请求参数
     * @return ModelEncodingItemDO
     */
     ModelEncodingItemDO convertToDO(ModelEncodingItemPageReqVO modelEncodingItemPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param modelEncodingItemSaveReqVO 保存请求参数
     * @return ModelEncodingItemDO
     */
     ModelEncodingItemDO convertToDO(ModelEncodingItemSaveReqVO modelEncodingItemSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param modelEncodingItemDO 实体对象
     * @return ModelEncodingItemRespVO
     */
     ModelEncodingItemRespVO convertToRespVO(ModelEncodingItemDO modelEncodingItemDO);

    /**
     * DOList 转换为 RespVOList
     * @param modelEncodingItemDOList 实体对象列表
     * @return List<ModelEncodingItemRespVO>
     */
     List<ModelEncodingItemRespVO> convertToRespVOList(List<ModelEncodingItemDO> modelEncodingItemDOList);
}
