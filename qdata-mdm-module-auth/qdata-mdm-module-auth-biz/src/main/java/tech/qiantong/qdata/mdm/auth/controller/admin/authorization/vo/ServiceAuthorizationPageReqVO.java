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

package tech.qiantong.qdata.mdm.auth.controller.admin.authorization.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.auth.api.enums.AuthorizationSubjectType;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import java.util.Date;
import java.util.List;

/** 服务授权分页查询参数。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ServiceAuthorizationPageReqVO extends PageParam {
    private AuthorizationSubjectType subjectType;
    private Long subjectId;
    private Long serviceId;
    /** 类目树选中域、目录或模型关联的服务范围。 */
    private List<Long> serviceIds;
    /** EFFECTIVE：有效，INACTIVE：未生效。 */
    private String displayStatus;
    private Date createTimeStart;
    private Date createTimeEnd;
}
