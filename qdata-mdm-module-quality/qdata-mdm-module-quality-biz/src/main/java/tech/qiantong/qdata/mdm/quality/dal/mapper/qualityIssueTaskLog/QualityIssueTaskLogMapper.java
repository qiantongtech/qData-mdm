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

package tech.qiantong.qdata.mdm.quality.dal.mapper.qualityIssueTaskLog;

import com.baomidou.mybatisplus.core.metadata.IPage;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskLog.vo.QualityIssueTaskLogPageReqVO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskLog.QualityIssueTaskLogDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mdm.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import org.apache.ibatis.annotations.Param;


/**
 * 问题整改记录日志Mapper接口
 *
 * @author qdata
 * @date 2026-09-23
 */
public interface QualityIssueTaskLogMapper extends BaseMapperX<QualityIssueTaskLogDO> {

    IPage<QualityIssueTaskLogDO> selectBatchPage(IPage<QualityIssueTaskLogDO> page,
            @Param("taskId") Long taskId);

    default PageResult<QualityIssueTaskLogDO> selectPage(QualityIssueTaskLogPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<QualityIssueTaskLogDO>()
                .eqIfPresent(QualityIssueTaskLogDO::getQualityIssueTaskId, reqVO.getQualityIssueTaskId())
                .eqIfPresent(QualityIssueTaskLogDO::getIssueId, reqVO.getIssueId())
                .eqIfPresent(QualityIssueTaskLogDO::getTaskSendId, reqVO.getTaskSendId())
                .eqIfPresent(QualityIssueTaskLogDO::getTaskHandlerId, reqVO.getTaskHandlerId())
                .eqIfPresent(QualityIssueTaskLogDO::getSendTime, reqVO.getSendTime())
                .eqIfPresent(QualityIssueTaskLogDO::getHandlerTime, reqVO.getHandlerTime())
                .eqIfPresent(QualityIssueTaskLogDO::getDescription, reqVO.getDescription())
                .eqIfPresent(QualityIssueTaskLogDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(QualityIssueTaskLogDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(QualityIssueTaskLogDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
