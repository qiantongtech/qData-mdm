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

package tech.qiantong.qdata.mdm.master.dal.dto.change;

import lombok.Data;

import java.util.List;

/**
 * 主数据维护审批分页的 Mapper 查询条件；排序列及方向由 XML 固定分支选择。
 */
@Data
public class MasterChangeRequestQueryDTO {
    /** 主数据模型 ID。 */
    private Long modelId;
    /** 申请变更类型。 */
    private String changeType;
    /** 审批状态。 */
    private String approvalStatus;
    /** 已转义并包含前后百分号的申请名称模糊参数。 */
    private String requestNameLike;
    /** 申请明细关联的主数据记录 ID。 */
    private Long masterDataId;
    /** 分类分支记录 ID 分批列表，每批最多 500 个。 */
    private List<List<Long>> categoryRecordIdBatches;
}
