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

package tech.qiantong.qdata.mdm.master.change.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/** 跨模块单条主数据申请，不包含融合处理或质检参数。 */
@Data
public class MasterChangeRequestSubmitReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 当前成功发布的模型物化实例ID。 */
    private Long instanceId;
    /** CREATE新增或UPDATE修改。 */
    private String mode;
    /** 修改时必填，新增时为空。 */
    private Long recordId;
    /** 分类模型目标父节点ID，空表示根节点。 */
    private Long parentId;
    /** 申请归属人ID，名称由master读取。 */
    private Long applicantId;
    /** MERGE或MANUAL，未传或空白时默认MERGE。 */
    private String changeSource;
    private String applyReason;
    /** 模型业务字段编码及最终取值，参考数据传数据项编码。 */
    private Map<String, String> values;
}
