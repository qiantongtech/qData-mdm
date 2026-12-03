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

package tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleSurvivor;

import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

/**
 * 生存规则 DO 对象 RULE_SURVIVOR
 *
 * @author qdata
 * @date 2026-09-17
 */
@Data
@TableName(value = "RULE_SURVIVOR")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("RULE_SURVIVOR_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RuleSurvivorDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 负责人用户ID */
    private Long responsibleUserId;

    @TableField(exist = false)
    private String responsibleUserName;

    @TableField(exist = false)
    private String responsibleUserPhone;

    /** 规则编码 */
    private String ruleCode;

    /** 规则名称 */
    private String ruleName;

    /** 主数据模型ID */
    private Long modelId;

    @TableField(exist = false)
    private String modelName;

    @TableField(exist = false)
    private Long mergeRecordCount;

    @TableField(exist = false)
    private String modelCode;

    @TableField(exist = false)
    private String modelType;

    @TableField(exist = false)
    private String modelIcon;

    @TableField(exist = false)
    private String modelDescription;

    @TableField(exist = false)
    private String projectName;

    @TableField(exist = false)
    private String layerName;

    /** 主数据模型版本号 */
    private String modelVersion;

    /** 模型字段 */
    private String modelFieldId;

    /** 配置异常标志;0正常，1配置异常 */
    private String abnormalFlag;

    /** 生存策略 */
    private String ruleType;

    /** 生存策略配置JSON字符串 */
    private String ruleConfig;

    /** 规则启用状态;0无效停用，1有效启用 */
    private Boolean validFlag;

    /** 规则说明 */
    private String description;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;


}
