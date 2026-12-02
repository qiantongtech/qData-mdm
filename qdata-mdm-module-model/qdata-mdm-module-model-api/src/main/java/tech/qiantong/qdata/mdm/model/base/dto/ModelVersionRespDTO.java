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

import lombok.*;

/**
 * 主数据模型版本 DTO 对象 MODEL_VERSION
 *
 * @author qdata
 * @date 2026-09-18
 */
@Data
public class ModelVersionRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 所属主数据模型ID，关联MODEL_BASE.ID；同一模型可以对应多个正式版本 */
    private Long modelId;

    /** 上一正式版本ID，关联MODEL_VERSION.ID；首次发布时为空 */
    private Long baseVersionId;

    /** 版本号 */
    private String versionNo;

    /** 发布时的模型业务说明快照 */
    private String description;

    /** 相对于上一版本的字段变更明细（JSON） */
    private String changeData;

    /** 是否有效；0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志；0：未删除，1：已删除 */
    private Boolean delFlag;

    /** 模型状态；0：草稿，1：已发布，2：修订中，3：已封存，4：已删除 */
    private Long status;


}
