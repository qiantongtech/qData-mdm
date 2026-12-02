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

package tech.qiantong.qdata.mdm.model.controller.admin.dict.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.mdm.common.annotation.Excel;
import java.util.Date;
import java.io.Serializable;

/**
 * 参考数据项 Response VO 对象 MODEL_DICT_TYPE
 *
 * @author qdata
 * @date 2026-09-16
 */
@Schema(description = "参考数据项 Response VO")
@Data
public class ModelDictDataRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "编号")
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "参考数据类型ID", example = "")
    private Long typeId;

    @Excel(name = "参考数据类型编码")
    @Schema(description = "参考数据类型编码")
    private String typeCode;

    @Excel(name = "项编码")
    @Schema(description = "项编码", example = "")
    private String code;

    @Excel(name = "项名称")
    @Schema(description = "项名称", example = "")
    private String name;

    @Excel(name = "排序号")
    @Schema(description = "排序号", example = "")
    private Long sortOrder;

    @Schema(description = "创建人", example = "")
    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Schema(description = "更新人", example = "")
    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Schema(description = "逻辑删除标志：0未删除，1已删除", example = "")
    private Boolean delFlag;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "是否有效；0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "创建人ID", example = "")
    private Long creatorId;

    @Schema(description = "更新人ID", example = "")
    private Long updaterId;

}
