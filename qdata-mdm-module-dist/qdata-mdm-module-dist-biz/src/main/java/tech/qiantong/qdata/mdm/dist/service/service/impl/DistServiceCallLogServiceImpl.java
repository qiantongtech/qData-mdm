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

package tech.qiantong.qdata.mdm.dist.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.dist.controller.admin.service.vo.DistServiceCallLogPageReqVO;
import tech.qiantong.qdata.mdm.dist.controller.admin.service.vo.DistServiceCallLogSummaryRespVO;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.service.DistServiceCallLogDO;
import tech.qiantong.qdata.mdm.dist.dal.mapper.service.DistServiceCallLogMapper;
import tech.qiantong.qdata.mdm.dist.util.DistServiceCallLogSummaryCalculator;
import tech.qiantong.qdata.mdm.dist.service.service.IDistServiceCallLogService;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 数据服务调用日志查询与写入，调用次数由已有日志计算。
 *
 * @author chentangwen
 */
@Service
public class DistServiceCallLogServiceImpl implements IDistServiceCallLogService {
    @Resource
    private DistServiceCallLogMapper mapper;

    @Override
    public PageResult<DistServiceCallLogDO> getPage(DistServiceCallLogPageReqVO request) {
        return mapper.selectPage(request);
    }

    @Override
    public DistServiceCallLogDO getById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public DistServiceCallLogSummaryRespVO getSummary(Long serviceId) {
        // 保留历史记录，使最近调用摘要不受近七天统计窗口限制。
        List<DistServiceCallLogDO> calls = mapper.selectList(new LambdaQueryWrapper<DistServiceCallLogDO>()
                .eq(DistServiceCallLogDO::getServiceId, serviceId)
                .orderByDesc(DistServiceCallLogDO::getCallTime));
        return DistServiceCallLogSummaryCalculator.calculate(calls, new Date());
    }

    @Override
    public Long record(DistServiceCallLogDO callLog) {
        if (callLog.getCallTime() == null) {
            callLog.setCallTime(new Date());
        }
        if (callLog.getValidFlag() == null) {
            callLog.setValidFlag("1");
        }
        if (callLog.getDelFlag() == null) {
            callLog.setDelFlag("0");
        }
        if (callLog.getAuthorizationNo() == null && callLog.getAuthorizationId() != null) {
            // 缺少业务单号时，以授权记录 ID 生成展示编号，不执行授权校验。
            callLog.setAuthorizationNo(String.format("SA-%08d", callLog.getAuthorizationId()));
        }
        mapper.insert(callLog);
        return callLog.getId();
    }
}
