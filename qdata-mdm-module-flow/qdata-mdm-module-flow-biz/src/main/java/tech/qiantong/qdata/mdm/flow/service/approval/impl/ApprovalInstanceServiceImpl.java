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

package tech.qiantong.qdata.mdm.flow.service.approval.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalSubmitSourceEnum;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalInstanceRespVO;
import tech.qiantong.qdata.mdm.flow.dal.dataobject.approval.ApprovalInstanceDO;
import tech.qiantong.qdata.mdm.flow.dal.mapper.approval.ApprovalInstanceMapper;
import tech.qiantong.qdata.mdm.flow.service.approval.ApprovalHandlerRegistry;
import tech.qiantong.qdata.mdm.flow.service.approval.IApprovalInstanceService;

import javax.annotation.Resource;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 审批实例登记与查询 Service 实现
 *
 * @author qdata
 */
@Service
public class ApprovalInstanceServiceImpl implements IApprovalInstanceService {
    private static final int DM_DUPLICATE_KEY = -6602;

    @Resource
    private ApprovalInstanceMapper mapper;

    @Resource
    private ApprovalHandlerRegistry handlerRegistry;

    @Override
    public void register(ApprovalInstanceDO instance) {
        if (findByProcessInstanceId(instance.getProcessInstanceId()) != null) {
            return;
        }
        try {
            mapper.insert(instance);
        } catch (DataIntegrityViolationException ex) {
            // 仅在确认同一流程实例已登记时忽略并发插入冲突。
            if (!isDuplicateKey(ex) || findByProcessInstanceId(instance.getProcessInstanceId()) == null) {
                throw ex;
            }
        }
    }

    private boolean isDuplicateKey(DataIntegrityViolationException ex) {
        // 达梦的唯一约束冲突由 Spring 转换为 DataIntegrityViolationException。
        Throwable cause = ex.getMostSpecificCause();
        return ex instanceof DuplicateKeyException
                || (cause instanceof SQLException && ((SQLException) cause).getErrorCode() == DM_DUPLICATE_KEY);
    }

    @Override
    public ApprovalInstanceDO findByProcessInstanceId(String processInstanceId) {
        return mapper.selectOne(new LambdaQueryWrapper<ApprovalInstanceDO>()
                .eq(ApprovalInstanceDO::getProcessInstanceId, processInstanceId));
    }

    @Override
    public ApprovalInstanceRespVO getApprovalInstance(String processInstanceId) {
        ApprovalInstanceDO instance = findByProcessInstanceId(processInstanceId);
        return instance == null ? null : toRespVO(instance);
    }

    @Override
    public List<ApprovalInstanceRespVO> getApprovalInstances(List<String> processInstanceIds) {
        if (processInstanceIds == null) {
            return Collections.emptyList();
        }
        // 先过滤空值并去重，多取一条用于判断是否超过 200 条。
        List<String> ids = processInstanceIds.stream().filter(StrUtil::isNotBlank).distinct()
                .limit(201).collect(Collectors.toList());
        if (ids.size() > 200) {
            throw new ServiceException("单次最多查询200条");
        }
        return ids.isEmpty() ? Collections.emptyList() : mapper.selectList(new LambdaQueryWrapper<ApprovalInstanceDO>()
                .in(ApprovalInstanceDO::getProcessInstanceId, ids)).stream()
                .map(this::toRespVO).collect(Collectors.toList());
    }

    private ApprovalInstanceRespVO toRespVO(ApprovalInstanceDO instance) {
        ApprovalInstanceRespVO response = BeanUtils.toBean(instance, ApprovalInstanceRespVO.class);
        response.setSubmitSource(ApprovalSubmitSourceEnum.getByCode(instance.getSubmitSource()).getCode());
        ApprovalHandler handler = handlerRegistry.get(instance.getBizType());
        if (handler != null) {
            response.setDetailType(handler.detailType());
        }
        return response;
    }

    @Override
    public List<ApprovalInstanceDO> findByBusiness(String bizType, String bizId) {
        return mapper.selectList(new LambdaQueryWrapper<ApprovalInstanceDO>()
                .eq(ApprovalInstanceDO::getBizType, bizType)
                .eq(ApprovalInstanceDO::getBizId, bizId)
                .orderByDesc(ApprovalInstanceDO::getSubmitTime, ApprovalInstanceDO::getId));
    }

    @Override
    public Map<String, String> findSystemProcessInstanceIds(String bizType, Collection<String> bizIds) {
        if (bizIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ApprovalInstanceDO> instances = mapper.selectList(new LambdaQueryWrapper<ApprovalInstanceDO>()
                .select(ApprovalInstanceDO::getBizId, ApprovalInstanceDO::getProcessInstanceId)
                .eq(ApprovalInstanceDO::getBizType, bizType)
                .in(ApprovalInstanceDO::getBizId, bizIds)
                .eq(ApprovalInstanceDO::getSubmitSource, ApprovalSubmitSourceEnum.SYSTEM.getCode())
                .eq(ApprovalInstanceDO::getValidFlag, true)
                .eq(ApprovalInstanceDO::getDelFlag, false)
                .orderByDesc(ApprovalInstanceDO::getSubmitTime, ApprovalInstanceDO::getId));
        Map<String, String> result = new HashMap<>();
        for (ApprovalInstanceDO instance : instances) {
            result.putIfAbsent(instance.getBizId(), instance.getProcessInstanceId());
        }
        return result;
    }
}
