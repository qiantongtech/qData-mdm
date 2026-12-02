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

package tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;
import java.util.Date;

/**
 * 问题数据明细 创建/修改 Request VO QUALITY_ISSUE_INFO
 *
 * @author qdata
 * @date 2026-09-23
 */
@Schema(description = "问题数据明细 Response VO")
@Data
public class QualityIssueInfoSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "质量问题ID", example = "")
    private Long issueId;

    @Schema(description = "质量规则ID", example = "")
    private Long qualityRuleId;

    @Schema(description = "模型字段ID", example = "")
    private Long modelColumnId;

    @Schema(description = "质量任务执行实例ID", example = "")
    private Long lastCheckInstanceId;

    @Schema(description = "问题项状态：1未解决、2已解决", example = "")
    @Size(max = 512, message = "问题项状态：1未解决、2已解决长度不能超过512个字符")
    private String status;

    @Schema(description = "规则检测失败原因", example = "")
    @Size(max = 512, message = "规则检测失败原因长度不能超过512个字符")
    private String failReason;

    @Schema(description = "最近一次检测失败时间", example = "")
    private Date lastFoundTime;

    @Schema(description = "是否有效；0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
