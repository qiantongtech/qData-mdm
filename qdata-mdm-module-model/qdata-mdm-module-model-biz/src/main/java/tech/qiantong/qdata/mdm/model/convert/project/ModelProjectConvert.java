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

package tech.qiantong.qdata.mdm.model.convert.project;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.model.controller.admin.project.vo.ModelProjectPageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.project.vo.ModelProjectRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.project.vo.ModelProjectSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.project.ModelProjectDO;


/**
 * 主数据域 Convert
 *
 * @author qdata
 * @date 2026-09-15
 */
@Mapper
public interface ModelProjectConvert {
    ModelProjectConvert INSTANCE = Mappers.getMapper(ModelProjectConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param modelProjectPageReqVO 请求参数
     * @return ModelProjectDO
     */
     ModelProjectDO convertToDO(ModelProjectPageReqVO modelProjectPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param modelProjectSaveReqVO 保存请求参数
     * @return ModelProjectDO
     */
     ModelProjectDO convertToDO(ModelProjectSaveReqVO modelProjectSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param modelProjectDO 实体对象
     * @return ModelProjectRespVO
     */
     ModelProjectRespVO convertToRespVO(ModelProjectDO modelProjectDO);

    /**
     * DOList 转换为 RespVOList
     * @param modelProjectDOList 实体对象列表
     * @return List<ModelProjectRespVO>
     */
     List<ModelProjectRespVO> convertToRespVOList(List<ModelProjectDO> modelProjectDOList);
}
