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

package tech.qiantong.qdata.mdm.master.service.change.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.master.change.dto.MasterChangeRequestSubmitReqDTO;
import tech.qiantong.qdata.mdm.master.change.dto.MasterChangeRequestSubmitRespDTO;
import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangeRequestSaveReqVO;
import tech.qiantong.qdata.mdm.master.service.change.IMasterChangeRequestService;
import tech.qiantong.qdata.mdm.master.service.change.maintenance.MasterMaintenanceValidator;
import tech.qiantong.qdata.mdm.master.service.change.service.MasterChangeRequestApi;
import tech.qiantong.qdata.mdm.system.service.ISysUserService;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** 对外参数转换，申请校验、落库和执行任务创建复用现有Service。 */
@Service
@RequiredArgsConstructor
public class MasterChangeRequestApiImpl implements MasterChangeRequestApi {
    private final IMasterChangeRequestService requestService;
    private final ISysUserService userService;

    private final MasterMaintenanceValidator maintenanceValidator;

    @Override
    public Map<String, String> validateCreateValues(Long instanceId, Map<String, String> values) {
        return maintenanceValidator.validateCreateValues(instanceId, normalizeValues(values));
    }

    @Override
    public MasterChangeRequestSubmitRespDTO submit(MasterChangeRequestSubmitReqDTO request) {
        if (request == null) throw new ServiceException("申请内容不能为空");
        String mode = request.getMode() == null ? "" : request.getMode().trim().toUpperCase(Locale.ROOT);
        if (!Arrays.asList("CREATE", "UPDATE").contains(mode))
            throw new ServiceException("跨模块申请仅支持CREATE或UPDATE");
        if (request.getApplicantId() == null || request.getApplicantId() <= 0)
            throw new ServiceException("申请人ID无效");
        SysUser user = userService.selectUserById(request.getApplicantId());
        if (user == null || !"0".equals(user.getStatus()) || !"0".equals(user.getDelFlag()))
            throw new ServiceException("申请人不存在或已停用");
        String applicantName = user.getNickName() == null || user.getNickName().trim().isEmpty()
                ? user.getUserName() : user.getNickName();
        String source = request.getChangeSource() == null || request.getChangeSource().trim().isEmpty()
                ? "MERGE" : request.getChangeSource();

        MasterChangeRequestSaveReqVO save = new MasterChangeRequestSaveReqVO();
        save.setMode(mode);
        save.setRecordId(request.getRecordId() == null ? null : request.getRecordId().toString());
        save.setParentId(request.getParentId() == null ? null : request.getParentId().toString());
        save.setApplyReason(request.getApplyReason());
        save.setValues(normalizeValues(request.getValues()));
        return BeanUtils.toBean(requestService.submitSingle(request.getInstanceId(), save,
                request.getApplicantId(), applicantName, source), MasterChangeRequestSubmitRespDTO.class);
    }

    /** 统一跨模块申请的字段键，与主数据维护元数据保持一致。 */
    private Map<String, String> normalizeValues(Map<String, String> submitted) {
        if (submitted == null) {
            return null;
        }
        Map<String, String> values = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : submitted.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.trim().isEmpty()) {
                throw new ServiceException("申请字段编码不能为空");
            }
            String code = key.toUpperCase(Locale.ROOT);
            if (values.containsKey(code) && !Objects.equals(values.get(code), entry.getValue())) {
                throw new ServiceException("申请包含大小写重复且值不一致的字段：" + code);
            }
            values.put(code, entry.getValue());
        }
        return values;
    }
}
