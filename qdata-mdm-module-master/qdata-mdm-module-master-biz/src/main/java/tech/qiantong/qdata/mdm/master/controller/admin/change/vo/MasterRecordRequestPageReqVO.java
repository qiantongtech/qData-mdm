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

package tech.qiantong.qdata.mdm.master.controller.admin.change.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 单条主数据关联的已提交维护申请筛选条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MasterRecordRequestPageReqVO extends MasterChangePageReqVO {
    /**
     * 在该主数据可见的已提交申请中，按流程实例 ID 做不区分大小写的子串匹配。
     */
    @Size(max = 100, message = "申请编号不能超过100字")
    private String requestNo;
    /**
     * 申请头的操作类型，按整单筛选，不使用批量明细各自的操作类型。
     */
    @Pattern(regexp = "^$|CREATE|UPDATE|BATCH_UPDATE|BATCH_IMPORT|STATUS_CHANGE|VERSION_RESTORE",
            message = "维护操作类型无效")
    private String changeType;
    /**
     * 申请审批状态：0 审批中、1 已通过、2 已驳回、3 已撤回、4 已终止。此入口不包含草稿。
     */
    @Pattern(regexp = "^$|[0-4]", message = "审批状态无效")
    private String approvalStatus;
}
