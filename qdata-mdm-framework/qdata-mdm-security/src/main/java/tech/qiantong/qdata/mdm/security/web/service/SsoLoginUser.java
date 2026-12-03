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

package tech.qiantong.qdata.mdm.security.web.service;

import java.util.Set;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.common.core.domain.model.LoginUser;

/**
 * 单点登录会话身份。
 *
 * <p>通过现有 Redis 多态序列化保留登录来源，无需修改 common 模块。
 * 普通登录仍使用 LoginUser，不参与认证中心的会话校验。</p>
 *
 * @author qdata
 */
public class SsoLoginUser extends LoginUser
{
    private static final long serialVersionUID = 1L;

    /** 认证中心账号 ID，与本平台用户 ID 分开保存。 */
    private String idHubId;

    /** Redis 反序列化使用的无参构造方法。 */
    public SsoLoginUser()
    {
    }

    public SsoLoginUser(SysUser user, Set<String> permissions, String idHubId)
    {
        super(user.getUserId(), user.getDeptId(), user, permissions);
        this.idHubId = idHubId;
    }

    public String getAuthType()
    {
        return "sso";
    }

    public String getIdHubId()
    {
        return idHubId;
    }

    public void setIdHubId(String idHubId)
    {
        this.idHubId = idHubId;
    }
}
