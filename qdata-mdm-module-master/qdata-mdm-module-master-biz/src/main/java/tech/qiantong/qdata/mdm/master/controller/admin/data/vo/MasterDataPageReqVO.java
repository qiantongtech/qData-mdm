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

package tech.qiantong.qdata.mdm.master.controller.admin.data.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import tech.qiantong.qdata.mdm.common.core.page.PageParam;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 权威主数据列表筛选。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MasterDataPageReqVO extends PageParam {
    /** 卡片携带的主模型ID；服务端核对成功发布实例归属。 */
    @javax.validation.constraints.Positive(message = "模型ID必须为正数")
    private Long modelId;
    /** 页面字段定义对应的成功发布版本。 */
    @javax.validation.constraints.Positive(message = "模型版本ID必须为正数")
    private Long modelVersionId;
    @Size(max = 100, message = "名称不能超过100字")
    private String name;
    @Pattern(regexp = "^$|[1-4]", message = "主数据状态无效")
    private String status;
    /** 主数据关联申请单的展示审批状态。 */
    @Pattern(regexp = "^$|[0-4]", message = "审批状态无效")
    private String approvalStatus;
    /** 来源系统 ID，通过有效来源记录映射筛选。 */
    @Size(max = 19, message = "来源系统ID长度不能超过19位")
    @Pattern(regexp = "^$|^[1-9]\\d*$", message = "来源系统ID格式无效")
    private String sourceSystem;
    /** 分类树节点的 ID。 */
    @Size(max = 19, message = "分类节点ID长度不能超过19位")
    @Pattern(regexp = "^$|^[1-9]\\d*$", message = "分类节点ID格式无效")
    private String treeId;

    /** 普通模型分类导航；四项必须同时传递，全部记录时均不传。 */
    @javax.validation.constraints.Positive
    private Long classificationFieldId;
    @Size(max = 19)
    @Pattern(regexp = "^[1-9]\\d*$")
    private String classificationNodeId;
    @javax.validation.constraints.Positive
    private Long classificationTargetVersionId;
    @Pattern(regexp = "^[a-f0-9]{64}$")
    private String classificationRevision;

    public MasterDataPageReqVO() {
        setPageSize(10);
    }
}
