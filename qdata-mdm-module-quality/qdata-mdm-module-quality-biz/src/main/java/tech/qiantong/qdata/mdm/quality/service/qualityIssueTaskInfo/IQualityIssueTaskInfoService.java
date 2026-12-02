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

package tech.qiantong.qdata.mdm.quality.service.qualityIssueTaskInfo;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskInfo.QualityIssueTaskInfoDO;

import java.util.Date;
import java.util.List;

/**
 * 整改任务明细查询和状态更新。
 */
public interface IQualityIssueTaskInfoService extends IService<QualityIssueTaskInfoDO> {

    /** 查询问题项此前下发的整改明细。 */
    List<QualityIssueTaskInfoDO> listByIssueInfoId(Long issueInfoId);

    /** 锁定明细，避免并发状态变更。 */
    QualityIssueTaskInfoDO lockInfo(Long id);

    /** 查询任务下的全部明细。 */
    List<QualityIssueTaskInfoDO> listByTaskId(Long taskId);

    /** 仅在原状态匹配时更新单条明细。 */
    int updateInfoStatus(Long id, String oldStatus, String status, String requirement,
                         Date rectificationTime, Long updaterId, String updateBy, Date updateTime);
}

