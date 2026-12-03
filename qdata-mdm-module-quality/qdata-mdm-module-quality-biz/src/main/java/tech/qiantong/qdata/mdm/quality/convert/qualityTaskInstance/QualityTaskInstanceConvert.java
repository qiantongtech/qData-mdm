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

package tech.qiantong.qdata.mdm.quality.convert.qualityTaskInstance;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityTaskInstance.vo.QualityTaskInstancePageReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityTaskInstance.vo.QualityTaskInstanceRespVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityTaskInstance.vo.QualityTaskInstanceSaveReqVO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityTaskInstance.QualityTaskInstanceDO;

import java.util.List;

/**
 * 主数据质量任务执行实例 Convert
 *
 * @author qdata
 * @date 2026-09-22
 */
@Mapper
public interface QualityTaskInstanceConvert {
    QualityTaskInstanceConvert INSTANCE = Mappers.getMapper(QualityTaskInstanceConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param qualityTaskInstancePageReqVO 请求参数
     * @return QualityTaskInstanceDO
     */
     QualityTaskInstanceDO convertToDO(QualityTaskInstancePageReqVO qualityTaskInstancePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param qualityTaskInstanceSaveReqVO 保存请求参数
     * @return QualityTaskInstanceDO
     */
     QualityTaskInstanceDO convertToDO(QualityTaskInstanceSaveReqVO qualityTaskInstanceSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param qualityTaskInstanceDO 实体对象
     * @return QualityTaskInstanceRespVO
     */
     QualityTaskInstanceRespVO convertToRespVO(QualityTaskInstanceDO qualityTaskInstanceDO);

    /**
     * DOList 转换为 RespVOList
     * @param qualityTaskInstanceDOList 实体对象列表
     * @return List<QualityTaskInstanceRespVO>
     */
     List<QualityTaskInstanceRespVO> convertToRespVOList(List<QualityTaskInstanceDO> qualityTaskInstanceDOList);
}
