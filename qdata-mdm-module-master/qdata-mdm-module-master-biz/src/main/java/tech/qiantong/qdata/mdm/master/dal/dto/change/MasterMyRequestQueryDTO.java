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

import java.util.Collections;
import java.util.List;

/**
 * 当前登录人已提交申请的查询条件。
 */
@Data
public class MasterMyRequestQueryDTO {

    /**
     * 当前登录人 ID。
     */
    private Long applicantId;
    /**
     * 下拉选择的申请人 ID，在当前登录人的申请范围内进一步筛选。
     */
    private Long selectedApplicantId;
    /**
     * 已转义的模糊查询参数，包含前后百分号。
     */
    private String keywordLike;
    /**
     * 流程实例 ID 命中的业务申请 ID 分组，未按申请编号筛选时为 null。
     */
    private List<List<Long>> processRequestIdGroups;
    /**
     * 申请名称模糊匹配条件，通配符已转义并在两端补入百分号。
     */
    private String targetNameLike;
    /**
     * 申请人昵称模糊匹配条件，只在本人申请的范围内生效。
     */
    private String applicantNameLike;
    /**
     * 通过已发布模型名称、编码命中的模型ID，每组不超过500个。
     */
    private List<List<Long>> keywordModelIdGroups = Collections.emptyList();
    /**
     * 申请变更类型。
     */
    private String changeType;
    /**
     * 主数据模型 ID。
     */
    private Long modelId;
    /**
     * 所选主数据域。
     */
    private Long projectId;
    /**
     * 当前目录及其下级目录 ID。
     */
    private List<Long> layerIds;
    /**
     * 审批状态。
     */
    private String approvalStatus;
    /**
     * 状态分组：ALL、PROCESSING 或 ENDED。
     */
    private String statusGroup;
}
