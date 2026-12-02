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

package tech.qiantong.qdata.mdm.auth.reference;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.auth.api.enums.AuthorizationSubjectType;
import tech.qiantong.qdata.mdm.auth.api.reference.AuthorizationModelResourceApi;
import tech.qiantong.qdata.mdm.auth.api.reference.AuthorizationServiceResourceApi;
import tech.qiantong.qdata.mdm.auth.api.reference.dto.AuthorizationModelFieldDTO;
import tech.qiantong.qdata.mdm.auth.api.reference.dto.AuthorizationReferenceDTO;
import tech.qiantong.qdata.mdm.auth.api.reference.dto.AuthorizationReferenceFieldDTO;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysDept;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysRole;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.system.service.ISysDeptService;
import tech.qiantong.qdata.mdm.system.service.ISysRoleService;
import tech.qiantong.qdata.mdm.system.service.ISysUserService;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/** 使用各模块公开接口补充授权展示信息。 */
@Service
public class AuthorizationReferenceServiceImpl implements AuthorizationReferenceService {
    @Resource
    private ISysUserService userService;
    @Resource
    private ISysRoleService roleService;
    @Resource
    private ISysDeptService deptService;
    @Resource
    private ObjectProvider<AuthorizationModelResourceApi> modelResourceApiProvider;
    @Resource
    private ObjectProvider<AuthorizationServiceResourceApi> serviceResourceApiProvider;

    @Override
    public AuthorizationReferenceDTO getSubject(AuthorizationSubjectType subjectType, Long subjectId) {
        if (subjectType == null || subjectId == null) {
            return null;
        }
        switch (subjectType) {
            case USER:
                SysUser user = userService.selectUserById(subjectId);
                return user == null ? null : reference(user.getUserId(), user.getUserName(), user.getNickName(), user.getRemark());
            case ROLE:
                SysRole role = roleService.selectRoleById(subjectId);
                return role == null ? null : reference(role.getRoleId(), role.getRoleKey(), role.getRoleName(), role.getRemark());
            case ORG:
                SysDept dept = deptService.selectDeptById(subjectId);
                return dept == null ? null : reference(dept.getDeptId(), String.valueOf(dept.getDeptId()), dept.getDeptName(), dept.getRemark());
            case CLIENT:
                AuthorizationServiceResourceApi api = serviceResourceApiProvider.getIfAvailable();
                return api == null ? null : api.getClients(Collections.singleton(subjectId)).get(subjectId);
            default:
                return null;
        }
    }

    @Override
    public Map<Long, AuthorizationReferenceDTO> getModels(Collection<Long> modelIds) {
        AuthorizationModelResourceApi api = modelResourceApiProvider.getIfAvailable();
        return api == null ? Collections.emptyMap() : api.getModels(modelIds);
    }

    @Override
    public Map<Long, AuthorizationModelFieldDTO> getModelFields(Collection<Long> fieldIds) {
        AuthorizationModelResourceApi api = modelResourceApiProvider.getIfAvailable();
        return api == null ? Collections.emptyMap() : api.getFields(fieldIds);
    }

    @Override
    public boolean modelResourceApiAvailable() {
        return modelResourceApiProvider.getIfAvailable() != null;
    }

    @Override
    public Map<Long, AuthorizationReferenceDTO> getServices(Collection<Long> serviceIds) {
        AuthorizationServiceResourceApi api = serviceResourceApiProvider.getIfAvailable();
        return api == null ? Collections.emptyMap() : api.getServices(serviceIds);
    }

    @Override
    public Map<Long, AuthorizationReferenceFieldDTO> getServiceFields(Collection<Long> fieldIds) {
        AuthorizationServiceResourceApi api = serviceResourceApiProvider.getIfAvailable();
        return api == null ? Collections.emptyMap() : api.getServiceFields(fieldIds);
    }

    @Override
    public boolean serviceResourceApiAvailable() {
        return serviceResourceApiProvider.getIfAvailable() != null;
    }

    private AuthorizationReferenceDTO reference(Long id, String code, String name, String description) {
        AuthorizationReferenceDTO result = new AuthorizationReferenceDTO();
        result.setId(id);
        result.setCode(code);
        result.setName(name);
        result.setDescription(description);
        return result;
    }
}
