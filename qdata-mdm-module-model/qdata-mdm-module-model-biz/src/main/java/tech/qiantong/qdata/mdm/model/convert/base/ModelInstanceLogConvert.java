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

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.model.base.dto.ModelInstanceLogReqDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelInstanceLogRespDTO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelInstanceLogDO;

import java.util.List;

/**
 * 模型发布阶段日志转换。
 */
@Mapper
public interface ModelInstanceLogConvert {
    /**
     * MapStruct生成的对象转换器，只负责复制字段，不查询或修改数据库。
     */
    ModelInstanceLogConvert INSTANCE = Mappers.getMapper(ModelInstanceLogConvert.class);

    /**
     * 将发布阶段日志请求转换为持久化对象；只转换数据，不执行数据库写入。
     *
     * @param reqDTO 发布阶段日志请求
     * @return 发布阶段日志持久化对象
     */
    ModelInstanceLogDO convertToDO(ModelInstanceLogReqDTO reqDTO);

    /**
     * 将发布阶段日志持久化对象转换为响应数据。
     *
     * @param dataObject 发布阶段日志持久化对象
     * @return 发布阶段日志响应数据
     */
    ModelInstanceLogRespDTO convertToRespDTO(ModelInstanceLogDO dataObject);

    /**
     * 按原列表顺序批量转换发布阶段日志响应数据。
     *
     * @param dataObjects 发布阶段日志持久化对象列表
     * @return 发布阶段日志响应列表
     */
    List<ModelInstanceLogRespDTO> convertToRespDTOList(List<ModelInstanceLogDO> dataObjects);
}
