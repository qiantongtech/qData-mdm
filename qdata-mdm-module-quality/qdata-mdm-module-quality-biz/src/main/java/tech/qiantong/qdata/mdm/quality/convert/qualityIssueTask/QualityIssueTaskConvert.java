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

package tech.qiantong.qdata.mdm.quality.convert.qualityIssueTask;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskPageReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskRespVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskSaveReqVO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTask.QualityIssueTaskDO;

/**
 * 问题整改任务 Convert
 *
 * @author qdata
 * @date 2026-09-23
 */
@Mapper
public interface QualityIssueTaskConvert {
    QualityIssueTaskConvert INSTANCE = Mappers.getMapper(QualityIssueTaskConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param qualityIssueTaskPageReqVO 请求参数
     * @return QualityIssueTaskDO
     */
     QualityIssueTaskDO convertToDO(QualityIssueTaskPageReqVO qualityIssueTaskPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param qualityIssueTaskSaveReqVO 保存请求参数
     * @return QualityIssueTaskDO
     */
     QualityIssueTaskDO convertToDO(QualityIssueTaskSaveReqVO qualityIssueTaskSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param qualityIssueTaskDO 实体对象
     * @return QualityIssueTaskRespVO
     */
     QualityIssueTaskRespVO convertToRespVO(QualityIssueTaskDO qualityIssueTaskDO);

    /**
     * DOList 转换为 RespVOList
     * @param qualityIssueTaskDOList 实体对象列表
     * @return List<QualityIssueTaskRespVO>
     */
     List<QualityIssueTaskRespVO> convertToRespVOList(List<QualityIssueTaskDO> qualityIssueTaskDOList);
}
