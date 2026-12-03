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

package tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 编码方案规则段 Request VO 对象 MODEL_ENCODING_ITEM
 *
 * @author qdata
 * @date 2026-09-17
 */
@Schema(description = "编码方案规则段 Request VO")
@Data
public class ModelEncodingItemPageReqVO extends PageParam {

    /** 是否有效；0：无效，1：有效。用于有效规则段下拉数据过滤。 */
    private Boolean validFlag;

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "编码版本ID", example = "")
    private Long encodingVersionId;

    @Schema(description = "规则段类型", example = "")
    private String type;

    @Schema(description = "排序号", example = "")
    private Long sortOrder;

    @Schema(description = "固定值/字段参数名称/日期时间输出格式", example = "")
    private String fixedValue;

    @Schema(description = "位数", example = "")
    private Long sequenceLength;

    @Schema(description = "流水号开始", example = "")
    private Long sequenceStart;

    @Schema(description = "补位字符", example = "")
    private String padChar;

    @Schema(description = "扩展配置JSON", example = "")
    private String config;


    @Schema(description = "重置方式", example = "")
    private String resetMethod;

    @Schema(description = "步长", example = "")
    private Long stepSize;



}
