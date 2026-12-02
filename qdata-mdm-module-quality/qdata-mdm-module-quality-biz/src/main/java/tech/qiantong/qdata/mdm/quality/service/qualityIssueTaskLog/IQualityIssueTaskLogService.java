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

package tech.qiantong.qdata.mdm.quality.service.qualityIssueTaskLog;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskLog.vo.QualityIssueTaskLogPageReqVO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskLog.QualityIssueTaskLogDO;

/**
 * 问题整改记录日志Service接口
 *
 * @author qdata
 * @date 2026-09-23
 */
public interface IQualityIssueTaskLogService extends IService<QualityIssueTaskLogDO> {

    /**
     * 获得问题整改记录日志分页列表
     *
     * @param pageReqVO 分页请求
     * @return 问题整改记录日志分页列表
     */
    PageResult<QualityIssueTaskLogDO> getQualityIssueTaskLogPage(QualityIssueTaskLogPageReqVO pageReqVO);

    /**
     * 获得问题整改记录日志详情
     *
     * @param id 问题整改记录日志编号
     * @return 问题整改记录日志
     */
    QualityIssueTaskLogDO getQualityIssueTaskLogById(Long id);

}
