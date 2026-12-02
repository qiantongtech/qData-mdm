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
import tech.qiantong.qdata.mdm.model.base.dto.ModelInstanceReqDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelInstanceRespDTO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelInstanceDO;

/**
 * 模型发布实例 Convert
 *
 * @author qdata
 * @date 2026-09-24
 */
@Mapper
public interface ModelInstanceConvert {
    ModelInstanceConvert INSTANCE = Mappers.getMapper(ModelInstanceConvert.class);

    /**
     * ReqDTO 转换为 DO
     * @param modelInstanceReqDTO 请求参数
     * @return ModelInstanceDO
     */
     ModelInstanceDO convertToDO(ModelInstanceReqDTO modelInstanceReqDTO);

    /**
     * DO 转换为 RespDTO
     * @param modelInstanceDO 实体对象
     * @return ModelInstanceRespDTO
     */
     ModelInstanceRespDTO convertToRespDTO(ModelInstanceDO modelInstanceDO);

    /**
     * DOList 转换为 RespDTOList
     * @param modelInstanceDOList 实体对象列表
     * @return List<ModelInstanceRespDTO>
     */
     List<ModelInstanceRespDTO> convertToRespDTOList(List<ModelInstanceDO> modelInstanceDOList);
}
