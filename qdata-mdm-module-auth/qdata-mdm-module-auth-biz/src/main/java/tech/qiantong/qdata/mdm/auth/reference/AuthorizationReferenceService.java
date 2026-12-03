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

import tech.qiantong.qdata.mdm.auth.api.enums.AuthorizationSubjectType;
import tech.qiantong.qdata.mdm.auth.api.reference.dto.AuthorizationModelFieldDTO;
import tech.qiantong.qdata.mdm.auth.api.reference.dto.AuthorizationReferenceDTO;
import tech.qiantong.qdata.mdm.auth.api.reference.dto.AuthorizationReferenceFieldDTO;

import java.util.Collection;
import java.util.Map;

/** 授权模块访问其他模块资源的统一入口。 */
public interface AuthorizationReferenceService {
    AuthorizationReferenceDTO getSubject(AuthorizationSubjectType subjectType, Long subjectId);

    Map<Long, AuthorizationReferenceDTO> getModels(Collection<Long> modelIds);

    Map<Long, AuthorizationModelFieldDTO> getModelFields(Collection<Long> fieldIds);

    boolean modelResourceApiAvailable();

    Map<Long, AuthorizationReferenceDTO> getServices(Collection<Long> serviceIds);

    Map<Long, AuthorizationReferenceFieldDTO> getServiceFields(Collection<Long> fieldIds);

    boolean serviceResourceApiAvailable();
}
