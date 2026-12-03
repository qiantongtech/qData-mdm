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

package tech.qiantong.qdata.mdm.model.encoding.dto;

import lombok.*;

/**
 * 编码方案规则段 DTO 对象 MODEL_ENCODING_ITEM
 *
 * @author qdata
 * @date 2026-09-17
 */
@Data
public class ModelEncodingItemRespDTO {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 编码版本ID */
    private Long encodingVersionId;

    /** 规则段类型 */
    private String type;

    /** 排序号 */
    private Long sortOrder;

    /** 固定值/字段参数名称/日期时间输出格式 */
    private String fixedValue;

    /** 位数 */
    private Long sequenceLength;

    /** 流水号开始 */
    private Long sequenceStart;

    /** 补位字符 */
    private String padChar;

    /** 扩展配置JSON */
    private String config;

    /** 逻辑删除标志：0未删除，1已删除 */
    private Boolean delFlag;

    /** 重置方式 */
    private String resetMethod;

    /** 步长 */
    private Long stepSize;

    /** 是否有效；0：无效，1：有效 */
    private Boolean validFlag;


}
