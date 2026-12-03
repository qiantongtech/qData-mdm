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

package tech.qiantong.qdata.mdm.dist.service.service;

import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.dist.controller.admin.service.vo.DistServiceCallLogPageReqVO;
import tech.qiantong.qdata.mdm.dist.controller.admin.service.vo.DistServiceCallLogSummaryRespVO;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.service.DistServiceCallLogDO;

/**
 * 数据服务调用记录的查询、统计和内部写入服务。
 *
 * @author chentangwen
 */
public interface IDistServiceCallLogService {
    /**
     * 按服务 ID 分页查询调用记录，按调用时间倒序返回。
     */
    PageResult<DistServiceCallLogDO> getPage(DistServiceCallLogPageReqVO request);

    /**
     * 查询单次调用记录；记录不存在或已逻辑删除时返回空。
     */
    DistServiceCallLogDO getById(Long id);

    /**
     * 统计近七天总数、成功数和失败数，并附历史最近一次调用摘要。
     */
    DistServiceCallLogSummaryRespVO getSummary(Long serviceId);

    /**
     * 补齐默认时间、状态及授权展示编号后写入记录，返回日志主键；摘要须由调用方脱敏。
     */
    Long record(DistServiceCallLogDO callLog);
}
