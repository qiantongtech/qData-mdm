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

package tech.qiantong.qdata.mdm.dist.dal.dataobject.service;

import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;
import tech.qiantong.qdata.mdm.dist.enums.service.DistServiceConstants;

/**
 * 数据服务字段配置 DO 对象 DIST_SERVICE_FIELD
 *
 * @author chentangwen
 * @date 2026-10-20
 */
@Data
@TableName(value = "DIST_SERVICE_FIELD")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DistServiceFieldDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 数据服务ID
     */
    private Long serviceId;

    /**
     * 模型字段ID
     */
    private Long modelColumnId;

    /**
     * 是否可作为查询条件；0：否，1：是
     */
    private String queryableFlag;

    /**
     * 是否作为响应字段输出；0：否，1：是
     */
    private String outputFlag;

    /**
     * 服务输出字段别名
     */
    private String fieldAlias;

    /**
     * 示例值
     */
    private String exampleValue;

    /**
     * 查询条件示例值
     */
    private String queryExampleValue;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 是否有效；0：无效，1：有效
     */
    private String validFlag;

    /**
     * 逻辑删除标志：0未删除，1已删除
     */
    @TableLogic(value = DistServiceConstants.NOT_DELETED, delval = DistServiceConstants.DELETED)
    private String delFlag;

    public Long getUpdaterId() {
        return getUpdatorId();
    }

    public void setUpdaterId(Long updaterId) {
        setUpdatorId(updaterId);
    }
}
