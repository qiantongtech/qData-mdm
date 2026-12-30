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

package tech.qiantong.qdata.mdm.model.controller.admin.base.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 原发布入口的处理结果，只返回状态和对象定位信息，不返回SQL、连接凭证或完整配置。
 */
@Data
public class ModelBasePublishRespVO {
    /**
     * 本次处理的主模型ID。
     */
    private Long modelId;
    /**
     * 本次新发布或恢复的原实例ID。
     */
    private Long instanceId;
    /**
     * 本次尝试发布的模型版本ID，失败时不代表该版本已生效。
     */
    private Long modelVersionId;
    /**
     * 本次成功生效的版本ID；本次失败或待提交时为空，不冒充已发布版本。
     */
    private Long publishedModelVersionId;
    /**
     * 本次发布之前的成功实例ID，首次发布为空。
     */
    private Long baseInstanceId;
    /**
     * APPROVING 表示已提交审批，SUCCEEDED 才表示物化成功。
     */
    private String status;
    /**
     * 发布审批流程实例，不是物化实例。
     */
    private String processInstanceId;
    /**
     * 当前处理阶段；补偿后为COMPENSATE，不能当作原始失败阶段。
     */
    private String currentStage;
    /**
     * 原始失败阶段，能够从本次上下文确定时返回。
     */
    private String failureStage;
    /**
     * 第一条失败或结果不明的SQL步骤序号，非SQL失败为空。
     */
    private Integer failedStepNo;
    /**
     * 可向用户展示的失败提示，不直接透传驱动异常。
     */
    private String failureReason;
    /**
     * 事务型DDL处理状态；无执行计划时为空。
     */
    private String ddlTransactionStatus;
    /**
     * 每条SQL的执行与补偿结果，不包含SQL正文及默认值。
     */
    private List<ModelPublishStepRespVO> steps = new ArrayList<>();
    /**
     * 尚未消除或无法确认的物理效果，不包含采集到的结构内容。
     */
    private List<ModelPublishRemainingEffectRespVO> remainingEffects = new ArrayList<>();

    /**
     * 用步骤序号对应实例中的原计划，正向执行结果与补偿结果分别展示。
     */
    @Data
    public static class ModelPublishStepRespVO {
        /**
         * 原计划中的SQL顺序号。
         */
        private Integer stepNo;
        /**
         * 正向执行状态。
         */
        private String status;
        /**
         * 安全补偿状态，不能把无需补偿理解为已回撤。
         */
        private String compensationStatus;
    }

    /**
     * 只指出哪个对象仍需处理，不返回完整数据库结构。
     */
    @Data
    public static class ModelPublishRemainingEffectRespVO {
        /**
         * 原计划步骤序号。
         */
        private Integer stepNo;
        /**
         * 涉及的表名。
         */
        private String tableName;
        /**
         * 涉及的字段名。
         */
        private String columnName;
        /**
         * 涉及的索引名。
         */
        private String indexName;
        /**
         * 是否已核实物理效果。
         */
        private String verificationStatus;
    }
}
