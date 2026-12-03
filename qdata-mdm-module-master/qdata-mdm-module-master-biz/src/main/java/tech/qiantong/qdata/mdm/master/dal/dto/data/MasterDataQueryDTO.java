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

package tech.qiantong.qdata.mdm.master.dal.dto.data;

import lombok.Data;

import java.util.Collection;
import java.util.Map;

/**
 * 权威主数据动态物理表查询条件。
 *
 * <p>字段值均由业务层完成格式和业务规则校验，数据访问层只负责绑定参数和生成动态表查询。</p>
 */
@Data
public class MasterDataQueryDTO {
    /** 发布元数据提供的逻辑列到真实列名映射。 */
    private Map<String, String> columnMappings;

    private Long modelId;
    private String nameColumn;
    private String status;
    private String name;
    private Collection<Long> categoryIds;
    /** 普通模型的分类业务列及按其发布类型转换后的关联键。 */
    private String classificationColumn;
    private Collection<Object> classificationValues;
    /**
     * 固定业务表筛选后允许查询的主数据记录 ID；动态物化表 Repository 只消费该结果。
     */
    private Collection<Long> recordIds;
}
