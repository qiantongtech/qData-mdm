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

import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 权威主数据直接维护审批分页筛选。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MasterChangeRequestPageReqVO extends PageParam {
    @Size(max = 128, message = "申请名称不能超过128字")
    private String requestName;
    @Size(max = 19, message = "主数据ID长度不能超过19位")
    @Pattern(regexp = "^$|^[1-9]\\d*$", message = "主数据ID格式无效")
    private String masterDataId;
    @Size(max = 100, message = "主数据名称不能超过100字")
    private String masterDataName;
    @Pattern(regexp = "^$|MANUAL|IMPORT|MERGE", message = "数据来源无效")
    private String dataSource;
    @Pattern(regexp = "^$|CREATE|UPDATE|BATCH_UPDATE|BATCH_IMPORT|STATUS_CHANGE|VERSION_RESTORE",
            message = "维护操作类型无效")
    private String changeType;
    @Pattern(regexp = "^$|[0-4]", message = "审批状态无效")
    private String approvalStatus;
    /** 分类树节点的 ID；分类模型按当前节点及其后代筛选审批单。 */
    @Size(max = 19, message = "分类节点ID长度不能超过19位")
    @Pattern(regexp = "^$|^[1-9]\\d*$", message = "分类节点ID格式无效")
    private String treeId;

    public MasterChangeRequestPageReqVO() {
        setPageSize(10);
    }
}
