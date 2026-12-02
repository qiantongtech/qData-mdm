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
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

/**
 * 主数据模型字段定义 DO 对象 MODEL_COLUMN
 *
 * @author qdata
 * @date 2026-09-20
 */
@Data
@TableName(value = "MODEL_COLUMN")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("MODEL_COLUMN_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ModelColumnDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属主数据模型ID，关联MODEL_BASE.ID */
    private Long modelId;

    /** 字段业务名称 */
    private String name;

    /** 字段编码 */
    private String code;

    /** 字段分类；SYSTEM：系统预置字段，BUSINESS：普通业务字段，RELATION：普通关联字段，CLASS：分类模型关联字段 */
    private String columnCategory;

    /** 平台逻辑数据类型；STRING、TEXT、INTEGER、DECIMAL、BOOLEAN、DATE、DATETIME */
    private String dataType;

    /** 字段长度；STRING表示字符长度，DECIMAL表示总有效数字位数，其他类型为空 */
    private Long dataLength;

    /** 小数位数，仅DECIMAL类型使用，不能大于DATA_LENGTH */
    private Long dataScale;

    /** 字段排序值 */
    private Integer sortOrder;

    /** 是否为系统主键字段；0：否，1：是；仅系统预置的主数据ID允许为1 */
    private Boolean primaryKeyFlag;

    /** 是否必填；0：否，1：是 */
    private Boolean requiredFlag;

    /** 是否要求业务值唯一；0：否，1：是 */
    private Boolean uniqueFlag;

    /** 是否为主数据名称字段；0：否，1：是；每个模型必须且只能有一个 */
    private Boolean nameFlag;

    /** 字段默认值文本；保存和发布前必须校验其与DATA_TYPE兼容 */
    private String defaultValue;

    /** 关联的参考数据集合ID，关联MODEL_DICT_DATA.ID；未关联参考数据时为空，不指向具体字典数据项 */
    private Long dictTypeId;

    /** 当前绑定的编码方案版本ID，关联MODEL_ENCODING_VERSION.ID；未配置自动编码时为空 */
    private Long encodingVersionId;

    /** 编码方式；MANUAL：手工录入，AUTOMATIC：自动编码 */
    private String encodingMode;

    /** 自动编码参数绑定配置 JSON；仅保存动态规则与当前字段的绑定关系。 */
    private String encodingRuleConfig;

    /** 字段业务含义或使用说明 */
    private String description;

    /** 删除标志；0：未删除，1：已删除；仅未正式发布的草稿字段允许逻辑删除 */
    @TableLogic
    private Boolean delFlag;

    /** 关联模型ID */
    private Long relatedModelId;

    /** 关联模型名称；详情查询时根据 RELATED_MODEL_ID 补充 */
    @TableField(exist = false)
    private String relatedModelName;

    /** 关联模型所属主数据域ID；详情查询时根据 RELATED_MODEL_ID 补充 */
    @TableField(exist = false)
    private Long relatedProjectId;

    /** 关联模型所属目录ID；详情查询时根据 RELATED_MODEL_ID 补充 */
    @TableField(exist = false)
    private Long relatedLayerId;

    /** 关联字段编码 */
    private String relatedCode;

    /** 展示字段编码 */
    private String displayCode;

    /** 节点选择规则；ANY：任意节点，LEAF：仅叶子节点 */
    private String nodeRule;

    /** 展示方式；NAME：节点名称，FULL_PATH：完整路径 */
    private String displayMode;
}
