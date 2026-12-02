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

package tech.qiantong.qdata.mdm.merge.domain.manage;

import lombok.Data;

import java.util.List;

/**
 * 合并管理解析后的查询条件，null 关联集合或状态集合表示不限制。
 *
 * @author chentangwen
 */
@Data
public class MergePendingQueryBO {

    /**
     * 处理类型对应的合并记录编号。
     */
    private List<Long> recordIds;

    /**
     * 组编号对应的候选组编号。
     */
    private List<Long> groupIds;

    /**
     * 兼容旧关键字时匹配的候选组编号。
     */
    private List<Long> keywordGroupIds;

    /**
     * 已展开的结果状态，null 表示查询全部状态。
     */
    private List<String> statuses;

    /**
     * 已规范化的业务名称。
     */
    private String businessName;

    /**
     * 兼容旧接口的关键字；显式指定组编号或业务名称时为空。
     */
    private String legacyKeyword;
}
