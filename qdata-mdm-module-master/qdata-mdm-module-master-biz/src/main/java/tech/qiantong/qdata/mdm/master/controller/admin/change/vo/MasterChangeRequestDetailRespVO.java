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
    /**
     * 维护申请主键，用于查询申请明细，不是工作流实例 ID。
     */
    private String requestId;
    /**
     * 页面展示的申请编号。草稿使用业务单号，已提交申请使用工作流实例 ID。
     */
    private String requestNo;
    /**
     * 维护申请名称，批量申请的多条明细共用同一名称。
     */
    private String requestName;
    /**
     * 申请所属的主数据模型 ID。
     */
    private String modelId;
    /**
     * 主数据模型名称，优先使用与申请版本匹配的模型信息。
     */
    private String modelName;
    /**
     * 主数据模型编码，与主数据记录编码不同。
     */
    private String modelCode;
    /**
     * 申请绑定的模型版本号，仅在实例和版本均匹配时返回。
     */
    private String modelVersion;
    /**
     * 申请绑定的模型发布实例 ID，用于读取字段配置，不是审批流程实例 ID。
     */
    private String instanceId;
    /**
     * 申请来源，例如 MANUAL 手工维护、MERGE 合并结果写入。
     */
    private String changeSource;
    /**
     * 申请人联系电话，仅在允许展示联系信息的入口返回。
     */
    private String applicantPhone;
    /**
     * 仅返回与申请版本一致的字段配置，历史快照独立于当前正式数据。
     */
    private List<MasterFieldRespDTO> fields;
    /**
     * 字段编码 -> 关联值 -> 显示名称或分类路径，不替换申请中的原始快照。
     */
    private Map<String, Map<String, String>> fieldValueLabels;
    /**
     * 整张申请的维护操作类型，批量导入时各明细可分别为新增或修改。
     */
    private String changeType;
    /**
     * 申请审批状态：0 审批中、1 已通过、2 已驳回、3 已撤回、4 已终止。另有 5 表示草稿。
     */
    private String approvalStatus;
    /**
     * 写入正式主数据的执行状态：0 未执行、1 执行中、2 执行成功、3 部分成功、4 执行失败。
     */
    private String executeStatus;
    /**
     * 申请人的展示名称，无法取得用户信息时可为空。
     */
    private String applicantName;
    /**
     * 提交维护申请时填写的原因。
     */
    private String applyReason;
    /**
     * 关联流程的实例 ID。优先使用工作流登记的编号，旧数据可回退到申请表的历史流程号。
     */
    private String flowInstanceId;
    /**
     * 由工作流登记或经任务鉴权确认的流程实例 ID，不使用历史流程号补齐。
     */
    private String processInstanceId;
    /**
     * 本人申请尚在审批时的当前办理节点。
     */
    private String currentNode;
    /**
     * 整张申请的明细条数。按单条主数据查看时可能多于本次返回的明细数。
     */
    private Integer itemCount;
    /**
     * 整张申请中执行成功的明细条数。
     */
    private Integer successItemCount;
    /**
     * 整张申请中执行失败的明细条数。
     */
    private Integer failItemCount;
    /**
     * 正式提交申请的时间，尚未提交的草稿为空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    /**
     * 审批通过时间，系统直接通过时等于提交时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approvedTime;

    /**
     * 申请处理结束时间。审批通过后仍需等待执行结果，不能用此字段代替审批通过时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;
    /**
     * 申请未继续执行的原因，如审批驳回意见或撤回说明。
     */
    private String terminateReason;
    /**
     * 写入正式主数据的执行说明，审批中的申请不展示。
     */
    private String executeMessage;
    /**
     * 本次查询范围内的申请明细；从单条主数据进入时不返回同批其他记录。
     */
    private List<MasterChangeRequestItemRespVO> items;
    /**
     * 批量导入申请对应的上传信息；历史申请无关联记录时为空。
     */
    private ImportInfo importInfo;

    /**
     * 批量导入时保存的原文件与校验统计，不等同于审批通过后的执行结果。
     */
    @Data
    public static class ImportInfo {
        /**
         * 上传时的原始文件名。
         */
        private String fileName;
        /**
         * 该批次选择的导入方式，决定如何处理已匹配和未匹配的记录。
         */
        private String importMode;
        /**
         * 导入使用的模板版本号。
         */
        private String templateVersionNo;
        /**
         * 导入批次的总行数，包括校验通过但无需处理的行。
         */
        private Integer totalCount;
        /**
         * 正式导入申请在整批校验通过后才建立，校验通过数等于导入总数（包含不处理行）。
         */
        private Integer passedCount;
    }
}
