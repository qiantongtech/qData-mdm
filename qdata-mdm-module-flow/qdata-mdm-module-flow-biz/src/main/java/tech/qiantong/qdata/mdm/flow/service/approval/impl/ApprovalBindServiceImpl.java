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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.common.core.domain.model.LoginUser;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.SecurityUtils;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalBizTypeRespVO;
import tech.qiantong.qdata.mdm.flow.controller.admin.approval.vo.ApprovalConfigSaveReqVO;
import tech.qiantong.qdata.mdm.flow.dal.dataobject.approval.ApprovalBindDO;
import tech.qiantong.qdata.mdm.flow.dal.mapper.approval.ApprovalBindMapper;
import tech.qiantong.qdata.mdm.flow.service.approval.ApprovalFlowCatalog;
import tech.qiantong.qdata.mdm.flow.service.approval.ApprovalHandlerRegistry;
import tech.qiantong.qdata.mdm.flow.service.approval.IApprovalBindService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 业务审批绑定 Service 实现
 *
 * @author qdata
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ApprovalBindServiceImpl extends ServiceImpl<ApprovalBindMapper, ApprovalBindDO> implements IApprovalBindService {

    @Resource
    private ApprovalHandlerRegistry handlerRegistry;

    @Resource
    private ApprovalFlowCatalog flowCatalog;

    @Override
    public String getFlowUniqueId(String bizType) {
        ApprovalBindDO bind = findByBizType(bizType);
        return bind == null ? null : StrUtil.emptyToNull(bind.getFlowUniqueId());
    }

    @Override
    public List<ApprovalBizTypeRespVO> listBizTypes() {
        Map<String, ApprovalBindDO> binds = this.lambdaQuery().eq(ApprovalBindDO::getValidFlag, true)
                .orderByAsc(ApprovalBindDO::getId).list().stream()
                .collect(Collectors.toMap(ApprovalBindDO::getBizType, Function.identity(), (a, b) -> a, LinkedHashMap::new));
        List<ApprovalBizTypeRespVO> result = new ArrayList<>();
        // 内置业务类型在前，顺序与处理器注册顺序一致
        for (ApprovalHandler handler : handlerRegistry.list()) {
            result.add(toVO(handler.bizType(), handler.bizName(), true, binds.remove(handler.bizType())));
        }
        // 其余为页面维护的自定义业务类型
        for (ApprovalBindDO bind : binds.values()) {
            result.add(toVO(bind.getBizType(), StrUtil.blankToDefault(bind.getBizName(), bind.getBizType()), false, bind));
        }
        return result;
    }

    private ApprovalBizTypeRespVO toVO(String bizType, String bizName, boolean builtIn, ApprovalBindDO bind) {
        ApprovalBizTypeRespVO vo = new ApprovalBizTypeRespVO();
        vo.setBizType(bizType);
        vo.setBizName(bizName);
        vo.setBuiltIn(builtIn);
        if (bind != null) {
            vo.setId(bind.getId().toString());
            vo.setRemark(bind.getRemark());
            vo.setCreateBy(bind.getCreateBy());
            vo.setCreateTime(bind.getCreateTime());
            vo.setUpdateBy(bind.getUpdateBy());
            vo.setUpdateTime(bind.getUpdateTime());
            if (StrUtil.isNotBlank(bind.getFlowUniqueId())) {
                ApprovalFlowCatalog.FlowOption flow = flowCatalog.getFlow(bind.getFlowUniqueId());
                vo.setFlowUniqueId(bind.getFlowUniqueId());
                vo.setFlowName(flow != null ? flow.getFlowName() : bind.getFlowName());
                vo.setFlowAvailable(flow != null);
            }
        }
        return vo;
    }

    @Override
    public void bind(String bizType, String flowUniqueId) {
        ApprovalBindDO bind = findByBizType(bizType);
        if (bind == null && !handlerRegistry.contains(bizType)) {
            throw new ServiceException("未知的业务类型：" + bizType);
        }
        ApprovalFlowCatalog.FlowOption flow = requireFlow(flowUniqueId);
        if (bind == null) {
            bind = ApprovalBindDO.builder().bizType(bizType).flowUniqueId(flowUniqueId).flowName(flow.getFlowName())
                    .validFlag(true).delFlag(false).build();
            auditCreate(bind);
            this.save(bind);
        } else {
            bind.setFlowUniqueId(flowUniqueId);
            bind.setFlowName(flow.getFlowName());
            auditUpdate(bind);
            this.updateById(bind);
        }
        log.info("业务审批绑定 bizType={} -> flow={}({})", bizType, flow.getFlowName(), flowUniqueId);
    }

    @Override
    public void unbind(List<Long> ids) {
        for (ApprovalBindDO bind : this.listByIds(ids)) {
            if (handlerRegistry.contains(bind.getBizType())) {
                this.removeById(bind.getId());
            } else {
                bind.setFlowUniqueId(null);
                bind.setFlowName(null);
                auditUpdate(bind);
                this.updateById(bind);
            }
        }
    }

    @Override
    public boolean isCustomBizType(String bizType) {
        return !handlerRegistry.contains(bizType) && findByBizType(bizType) != null;
    }

    @Override
    public String getBizName(String bizType) {
        ApprovalHandler handler = handlerRegistry.get(bizType);
        if (handler != null) {
            return handler.bizName();
        }
        ApprovalBindDO bind = findByBizType(bizType);
        return bind == null ? bizType : StrUtil.blankToDefault(bind.getBizName(), bizType);
    }

    @Override
    public void createConfig(ApprovalConfigSaveReqVO req) {
        String bizType = req.getBizType();
        if (handlerRegistry.contains(bizType)) {
            throw new ServiceException("业务类型“" + bizType + "”是内置业务类型，请直接修改其配置");
        }
        if (findByBizType(bizType) != null) {
            throw new ServiceException("业务类型“" + bizType + "”已存在");
        }
        if (StrUtil.isBlank(req.getBizName())) {
            throw new ServiceException("业务名称不能为空");
        }
        ApprovalFlowCatalog.FlowOption flow = StrUtil.isBlank(req.getFlowUniqueId()) ? null : requireFlow(req.getFlowUniqueId());
        ApprovalBindDO bind = ApprovalBindDO.builder().bizType(bizType).bizName(req.getBizName().trim())
                .flowUniqueId(flow == null ? null : flow.getFlowUniqueId()).flowName(flow == null ? null : flow.getFlowName())
                .validFlag(true).delFlag(false).build();
        bind.setRemark(req.getRemark());
        auditCreate(bind);
        this.save(bind);
        log.info("新增业务审批配置 bizType={} flow={}", bizType, req.getFlowUniqueId());
    }

    @Override
    public void updateConfig(ApprovalConfigSaveReqVO req) {
        String bizType = req.getBizType();
        boolean builtIn = handlerRegistry.contains(bizType);
        ApprovalBindDO bind = findByBizType(bizType);
        if (bind == null && !builtIn) {
            throw new ServiceException("业务类型“" + bizType + "”不存在或已被删除");
        }
        if (!builtIn && StrUtil.isBlank(req.getBizName())) {
            throw new ServiceException("业务名称不能为空");
        }
        ApprovalFlowCatalog.FlowOption flow = null;
        if (StrUtil.isNotBlank(req.getFlowUniqueId())) {
            // 流程未改动时保留原绑定，即使该流程已停用；改动时必须选择可用流程
            boolean unchanged = bind != null && req.getFlowUniqueId().equals(bind.getFlowUniqueId());
            flow = unchanged ? flowCatalog.getFlow(req.getFlowUniqueId()) : requireFlow(req.getFlowUniqueId());
        }
        boolean create = bind == null;
        if (create) {
            bind = ApprovalBindDO.builder().bizType(bizType).validFlag(true).delFlag(false).build();
        }
        // 内置业务类型的名称由审批处理器决定，不落库
        bind.setBizName(builtIn ? null : req.getBizName().trim());
        if (StrUtil.isBlank(req.getFlowUniqueId())) {
            bind.setFlowUniqueId(null);
            bind.setFlowName(null);
        } else {
            bind.setFlowUniqueId(req.getFlowUniqueId());
            if (flow != null) {
                bind.setFlowName(flow.getFlowName());
            }
        }
        bind.setRemark(StrUtil.nullToEmpty(req.getRemark()));
        if (create) {
            auditCreate(bind);
            this.save(bind);
        } else {
            auditUpdate(bind);
            this.updateById(bind);
        }
        log.info("修改业务审批配置 bizType={} flow={}", bizType, req.getFlowUniqueId());
    }

    @Override
    public void removeConfigs(List<Long> ids) {
        this.removeByIds(ids);
        log.info("删除业务审批配置 ids={}", ids);
    }

    private ApprovalFlowCatalog.FlowOption requireFlow(String flowUniqueId) {
        ApprovalFlowCatalog.FlowOption flow = flowCatalog.getFlow(flowUniqueId);
        if (flow == null) {
            throw new ServiceException("审批流程不存在或已停用");
        }
        return flow;
    }

    private ApprovalBindDO findByBizType(String bizType) {
        return this.lambdaQuery().eq(ApprovalBindDO::getBizType, bizType).eq(ApprovalBindDO::getValidFlag, true)
                .last("LIMIT 1").one();
    }

    private void auditCreate(ApprovalBindDO bind) {
        Date now = new Date();
        bind.setCreateTime(now);
        bind.setUpdateTime(now);
        LoginUser loginUser = currentLoginUser();
        if (loginUser != null) {
            bind.setCreatorId(loginUser.getUserId());
            bind.setUpdatorId(loginUser.getUserId());
            if (loginUser.getUser() != null) {
                String nickName = loginUser.getUser().getNickName();
                bind.setCreateBy(nickName);
                bind.setUpdateBy(nickName);
            }
        }
    }

    private void auditUpdate(ApprovalBindDO bind) {
        bind.setUpdateTime(new Date());
        LoginUser loginUser = currentLoginUser();
        if (loginUser != null) {
            bind.setUpdatorId(loginUser.getUserId());
            if (loginUser.getUser() != null) {
                bind.setUpdateBy(loginUser.getUser().getNickName());
            }
        }
    }

    private LoginUser currentLoginUser() {
        try {
            return SecurityUtils.getLoginUser();
        } catch (Exception e) {
            return null;
        }
    }
}
