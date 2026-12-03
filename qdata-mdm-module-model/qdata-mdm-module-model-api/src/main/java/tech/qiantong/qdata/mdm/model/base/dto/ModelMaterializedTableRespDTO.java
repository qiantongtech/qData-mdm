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

package tech.qiantong.qdata.mdm.model.base.dto;

import lombok.Data;

import java.util.Date;

/**
 * 成功物化表定义返回信息。
 */
@Data
public class ModelMaterializedTableRespDTO {

    /**
     * 成功物化表定义ID
     */
    private Long id;

    /**
     * 本次成功发布记录ID
     */
    private Long instanceId;

    /**
     * 当前物化表对应模型ID，主模型和子模型均保存自己的ID
     */
    private Long modelId;

    /**
     * 主模型为0，子模型为所属主模型ID
     */
    private Long parentId;

    /**
     * SOURCE来源/AUTHORITY权威；不通过解析表名前缀决定用途
     */
    private String tableRole;

    /**
     * 本成功实例内、同角色的主物化表记录ID，主表为空
     */
    private Long parentTableId;

    /**
     * 实际业务数据源，类型/连接从可信配置读取
     */
    private Long datasourceId;

    /**
     * 实际核验的物理表名
     */
    private String tableName;

    /**
     * 数据库真实表注释，与模型展示中文名分开
     */
    private String tableComment;

    /**
     * 实际主键与索引JSON，含索引名、用途/规则、唯一性和成员顺序
     */
    private String indexDefinition;

    /**
     * 本次成功结构中是否启用，停用表及其结构仍保留
     */
    private Boolean enabledFlag;

    /**
     * 本次结构核验时间
     */
    private Date verifiedTime;

    /**
     * 系统有效标志，1有效、0无效
     */
    private Boolean validFlag;

    /**
     * 系统逻辑删除标志，0未删除、1已删除；不删除实际物理表或字段
     */
    private Boolean delFlag;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人ID
     */
    private Long updaterId;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 备注
     */
    private String remark;

}
