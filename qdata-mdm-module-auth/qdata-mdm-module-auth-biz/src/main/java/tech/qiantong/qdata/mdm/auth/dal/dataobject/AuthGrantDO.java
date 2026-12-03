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

package tech.qiantong.qdata.mdm.auth.dal.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import java.util.Date;

/** 数据授权主记录。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("AUTH_GRANT")
public class AuthGrantDO extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String grantNo;
    private String grantName;
    private String subjectType;
    private Long subjectId;
    @TableField("INCLUDE_CHILD_ORG_FLAG")
    private String includeChildOrgFlag;
    private Long modelId;
    @TableField("DATA_SCOPE_TYPE")
    private String dataScopeType;
    @TableField("DATA_SCOPE_CONFIG")
    private String dataScopeConfig;
    @TableField("OPERATION_SCOPE")
    private String operationScope;
    @TableField("EFFECTIVE_TIME")
    private Date effectiveTime;
    @TableField("EXPIRE_TIME")
    private Date expireTime;
    private String status;
    private Date revokeTime;
    private String revokeBy;
    private String validFlag;
    @TableLogic(value = "0", delval = "1")
    private String delFlag;
    private Long creatorId;
    private Long updaterId;
}
