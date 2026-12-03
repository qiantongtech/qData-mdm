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

package tech.qiantong.qdata.mdm.master.controller.admin.change.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import javax.validation.Valid;

/**
 * 主数据变更申请中的子模型维护内容。
 */
@Data
@Schema(description = "主数据子模型维护请求")
public class MasterChangeSubmodelSaveReqVO {
    @NotBlank(message = "子模型ID不能为空")
    @Size(max = 19, message = "子模型ID长度不能超过19位")
    @Pattern(regexp = "^[1-9]\\d*$", message = "子模型ID格式无效")
    @Schema(description = "子模型 ID")
    private String submodelId;

    @Size(max = 256, message = "子模型名称不能超过256字")
    @Schema(description = "子模型名称")
    private String submodelName;

    /** CREATE / UPDATE / DELETE */
    @NotBlank(message = "子模型变更类型不能为空")
    @Pattern(regexp = "CREATE|UPDATE|DELETE", message = "子模型变更类型无效")
    @Schema(description = "子模型操作类型：CREATE、UPDATE、DELETE")
    private String operation;

    /** UPDATE / DELETE 时为原子记录 ID，CREATE 时为空。 */
    @Size(max = 19, message = "子数据ID长度不能超过19位")
    @Pattern(regexp = "^$|^[1-9]\\d*$", message = "子数据ID格式无效")
    @Schema(description = "主数据记录 ID；新增时为空，其他操作的必填规则由业务层校验")
    private String recordId;

    @Size(max = 200, message = "子模型字段数量不能超过200个")
    @Schema(description = "当前模型的业务字段编码及取值")
    private Map<@NotBlank(message = "子模型字段编码不能为空")
            @Size(max = 128, message = "子模型字段编码不能超过128字") String,
            @Size(max = 65535, message = "子模型字段内容不能超过65535字") String> values;
}
