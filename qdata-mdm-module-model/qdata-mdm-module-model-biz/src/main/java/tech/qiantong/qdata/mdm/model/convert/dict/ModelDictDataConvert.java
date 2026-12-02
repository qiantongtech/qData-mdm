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

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.model.controller.admin.dict.vo.ModelDictDataPageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.dict.vo.ModelDictDataRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.dict.vo.ModelDictDataSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.dict.ModelDictDataDO;

import java.util.List;

/**
 * 参考数据项 Convert
 *
 * @author qdata
 * @date 2026-09-16
 */
@Mapper
public interface ModelDictDataConvert {
    ModelDictDataConvert INSTANCE = Mappers.getMapper(ModelDictDataConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param modelDictDataPageReqVO 请求参数
     * @return ModelDictDataDO
     */
     ModelDictDataDO convertToDO(ModelDictDataPageReqVO modelDictDataPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param modelDictDataSaveReqVO 保存请求参数
     * @return ModelDictDataDO
     */
     ModelDictDataDO convertToDO(ModelDictDataSaveReqVO modelDictDataSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param modelDictDataDO 实体对象
     * @return ModelDictDataRespVO
     */
     ModelDictDataRespVO convertToRespVO(ModelDictDataDO modelDictDataDO);

    /**
     * DOList 转换为 RespVOList
     * @param modelDictDataDOList 实体对象列表
     * @return List<ModelDictDataRespVO>
     */
     List<ModelDictDataRespVO> convertToRespVOList(List<ModelDictDataDO> modelDictDataDOList);
}
