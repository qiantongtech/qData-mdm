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

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterFieldRespDTO;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 直接维护审批申请单只读详情。
 */
@Data
public class MasterChangeRequestDetailRespVO {
    private String requestId;
    private String requestNo;
    private String requestName;
    private String modelId;
    private String modelName;
    private String instanceId;
    private String changeSource;
    private String applicantPhone;
    /** 仅返回与申请版本一致的字段配置，历史快照独立于当前正式数据。 */
    private List<MasterFieldRespDTO> fields;
    /** 字段编码 -> 关联值 -> 显示名称或分类路径，不替换申请中的原始快照。 */
    private Map<String, Map<String, String>> fieldValueLabels;
    private String changeType;
    private String approvalStatus;
    private String executeStatus;
    private String applicantName;
    private String applyReason;
    private String flowInstanceId;
    private Integer itemCount;
    private Integer successItemCount;
    private Integer failItemCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;
    private String terminateReason;
    private String executeMessage;
    private List<MasterChangeRequestItemRespVO> items;
    /** 批量导入申请对应的上传信息；历史申请无关联记录时为空。 */
    private ImportInfo importInfo;

    @Data
    public static class ImportInfo {
        private String fileName;
        private String importMode;
        private String templateVersionNo;
        private Integer totalCount;
        /** 正式导入申请在整批校验通过后才建立，校验通过数等于导入总数（包含不处理行）。 */
        private Integer passedCount;
    }
}
