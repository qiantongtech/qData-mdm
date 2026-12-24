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

package tech.qiantong.qdata.mdm.flow.dal.dataobject.approval;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

/**
 * 业务审批配置 DO 对象 FLOW_APPROVAL_BIND：业务类型 → 审批流程。
 * 内置业务类型（代码注册了审批处理器）只在绑定流程后才有记录；自定义业务类型以本表记录为准。
 *
 * @author qdata
 */
@Data
@TableName(value = "FLOW_APPROVAL_BIND")
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalBindDO extends BaseEntity {

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务类型 */
    private String bizType;

    /** 业务名称（自定义业务类型使用；内置业务类型以审批处理器的名称为准） */
    private String bizName;

    /** 流程唯一标识（工作流 process.unique_id，流程重新发布不变），未绑定时为空 */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String flowUniqueId;

    /** 流程名称（绑定时的快照，仅用于展示） */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String flowName;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    @TableLogic
    private Boolean delFlag;
}
