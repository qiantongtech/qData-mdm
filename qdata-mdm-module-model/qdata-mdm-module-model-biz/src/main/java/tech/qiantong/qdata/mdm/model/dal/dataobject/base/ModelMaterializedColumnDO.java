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

package tech.qiantong.qdata.mdm.model.dal.dataobject.base;

import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

/**
 * 成功物化字段定义 DO，对应 MODEL_MATERIALIZED_COLUMN。
 *
 * @author qdata
 */
@Data
@TableName("MODEL_MATERIALIZED_COLUMN")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ModelMaterializedColumnDO extends BaseEntity {

    /**
     * 成功物化字段定义ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属成功物化表记录
     */
    private Long materializedTableId;

    /**
     * 业务字段稳定ID，业务字段必须填
     */
    private Long modelFieldId;

    /**
     * 系统列固定标识，如ID/PARENT_ID/CATEGORY_ID
     */
    private String systemFieldKey;

    /**
     * 数据库真实列名
     */
    private String columnName;

    /**
     * 平台统一类型STRING/TEXT/INTEGER/DECIMAL/DATE/DATETIME/BOOLEAN，用于模型比较
     */
    private String logicalType;

    /**
     * 真实数据库类型，如VARCHAR2/NUMBER/TIMESTAMP，用于结构核验
     */
    private String physicalType;

    /**
     * 实际字符串长度，其他类型按适用情况为空
     */
    private Long characterLength;

    /**
     * CHAR/BYTE长度语义，不适用为空
     */
    private String lengthUnit;

    /**
     * 实际数字精度
     */
    private Integer numericPrecision;

    /**
     * 实际数字小数位
     */
    private Integer numericScale;

    /**
     * 1允许空、0非空，保存真实约束
     */
    private Boolean nullable;

    /**
     * 实际默认值，无默认值为SQL NULL；不与文本NULL混淆
     */
    private String defaultValue;

    /**
     * 是否主键成员，顺序见表的索引JSON
     */
    private Boolean primaryKeyFlag;

    /**
     * 是否数据库自增/identity，按元数据核验
     */
    private Boolean identityFlag;

    /**
     * 数据库实际列序号，不是页面顺序
     */
    private Integer columnPosition;

    /**
     * 数据库真实列注释
     */
    private String columnComment;

    /**
     * 1系统列、0业务列
     */
    private Boolean systemFlag;

    /**
     * 本次成功版本启用状态，停用列继续保留
     */
    private Boolean enabledFlag;

    /**
     * 系统有效标志，1有效、0无效
     */
    private Boolean validFlag;

    /**
     * 系统逻辑删除标志，0未删除、1已删除；不删除实际物理表或字段
     */
    @TableLogic
    private Boolean delFlag;

}
