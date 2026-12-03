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

package tech.qiantong.qdata.mdm.model.project.dto;

import lombok.*;

/**
 * 主数据域 DTO 对象 MODEL_PROJECT
 *
 * @author qdata
 * @date 2026-09-15
 */
@Data
public class ModelProjectRespDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 主数据域编码
     */
    private String code;

    /**
     * 主数据域名称
     */
    private String name;

    /**
     * 主数据域图标路径，未配置时前端显示默认图标。
     */
    private String icon;

    /**
     * 负责人用户ID，关联系统用户。
     */
    private Long responsibleUserId;

    /**
     * 描述
     */
    private String description;

    /**
     * 逻辑删除标志：0未删除，1已删除
     */
    private Boolean delFlag;

    /**
     * 逻辑删除标志：0未删除，1已删除
     */
    private Boolean validFlag;

}
