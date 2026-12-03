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
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingPageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.encoding.ModelEncodingDO;

import java.util.List;

/**
 * 编码方案 Convert
 *
 * @author qdata
 * @date 2026-09-16
 */
@Mapper
public interface ModelEncodingConvert {
    ModelEncodingConvert INSTANCE = Mappers.getMapper(ModelEncodingConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param modelEncodingPageReqVO 请求参数
     * @return ModelEncodingDO
     */
     ModelEncodingDO convertToDO(ModelEncodingPageReqVO modelEncodingPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param modelEncodingSaveReqVO 保存请求参数
     * @return ModelEncodingDO
     */
     ModelEncodingDO convertToDO(ModelEncodingSaveReqVO modelEncodingSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param modelEncodingDO 实体对象
     * @return ModelEncodingRespVO
     */
     ModelEncodingRespVO convertToRespVO(ModelEncodingDO modelEncodingDO);

    /**
     * DOList 转换为 RespVOList
     * @param modelEncodingDOList 实体对象列表
     * @return List<ModelEncodingRespVO>
     */
     List<ModelEncodingRespVO> convertToRespVOList(List<ModelEncodingDO> modelEncodingDOList);
}
