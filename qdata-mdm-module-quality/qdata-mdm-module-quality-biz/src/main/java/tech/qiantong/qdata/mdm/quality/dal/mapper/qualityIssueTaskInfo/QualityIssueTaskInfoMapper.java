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

package tech.qiantong.qdata.mdm.quality.dal.mapper.qualityIssueTaskInfo;

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskInfo.QualityIssueTaskInfoDO;

import java.util.Date;
import java.util.List;

/**
 * 整改任务明细查询和状态更新。
 */
public interface QualityIssueTaskInfoMapper extends BaseMapperX<QualityIssueTaskInfoDO> {
    /** 查询问题项此前下发的整改明细。 */
    List<QualityIssueTaskInfoDO> selectRelatedByIssueInfoId(@Param("issueInfoId") Long issueInfoId);

    /** 锁定问题项明细，避免重复点击覆盖状态。 */
    QualityIssueTaskInfoDO lockInfo(@Param("id") Long id);

    /** 按任务查询明细，供完成状态同步与详情展示使用。 */
    List<QualityIssueTaskInfoDO> selectByTaskId(@Param("taskId") Long taskId);

    /** 按原状态更新单条问题项。 */
    int updateInfoStatus(@Param("id") Long id, @Param("oldStatus") String oldStatus,
                         @Param("status") String status, @Param("requirement") String requirement,
                         @Param("rectificationTime") Date rectificationTime,
                         @Param("updaterId") Long updaterId, @Param("updateBy") String updateBy,
                         @Param("updateTime") Date updateTime);
}
