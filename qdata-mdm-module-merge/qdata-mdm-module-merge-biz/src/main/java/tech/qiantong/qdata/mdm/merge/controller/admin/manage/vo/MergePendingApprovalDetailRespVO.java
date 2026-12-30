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

package tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo;

import lombok.Value;

import java.util.*;

/**
 * 合并结果审批详情
 *
 * @author qdata
 */
@Value
public class MergePendingApprovalDetailRespVO {

    /**
     * 申请编号：本次提交的流程实例 ID。
     */
    String requestNo;

    /**
     * 合并组编号
     */
    String groupNo;

    /**
     * 业务名称
     */
    String businessName;

    /**
     * 合并结果关联的主数据模型 ID。
     */
    String modelId;
    /**
     * 本次合并所用的模型版本号，不是合并结果的修订号。
     */
    String modelVersion;

    /**
     * 主数据模型名称
     */
    String modelName;

    /**
     * 主数据模型编码
     */
    String modelCode;

    /**
     * 来源记录数
     */
    Integer sourceCount;

    /**
     * 提交原因
     */
    String submitReason;

    /**
     * 驳回原因
     */
    String rejectionReason;

    /**
     * 参与审批的合并结果字段
     */
    List<Field> fields;

    /**
     * 按成员顺序排列的固定版本快照，只返回审批字段的展示值。
     */
    List<Source> sources;

    /**
     * 将本次送审的结果和来源候选值转换为审批对照表，排除系统字段。
     * 每个来源版本对应一列，来源序号按首次出现的顺序分配。
     *
     * @param detail 由本次送审日志还原的合并结果及其来源候选值
     * @param requestNo 本次提交的流程实例 ID
     * @param labels 按大写字段路径索引的编码与展示值映射
     * @return 按来源版本编号、可逐字段比对最终值的审批详情
     */
    public static MergePendingApprovalDetailRespVO from(MergePendingDetailRespVO detail, String requestNo,
                                                        Map<String, Map<String, String>> labels) {
        Map<Long, Source> sources = new LinkedHashMap<>();
        List<Field> fields = new ArrayList<>();
        for (MergePendingFieldRespVO field : detail.getFields()) {
            if ("SYSTEM".equalsIgnoreCase(field.getColumnCategory())) continue;
            String path = field.getFieldPath();
            Map<String, String> options = labels.getOrDefault(path.toUpperCase(Locale.ROOT), Collections.emptyMap());
            // 同一系统可能有多条来源，按版本关联，不能按系统编码或相同的值推断取值来源。
            Source selected = null;
            for (MergeFieldCandidateRespVO candidate : field.getCandidates()) {
                Long version = candidate.getSourceVersionId();
                Source source = sources.computeIfAbsent(version, id -> new Source(sources.size() + 1,
                        candidate.getSystemCode(), candidate.getSystemName(), new LinkedHashMap<>()));
                source.values.put(path, display(options, candidate.getValue()));
                if (version != null && version.equals(field.getSourceVersionId())) selected = source;
            }
            fields.add(new Field(path, field.getColumnName(), field.getFinalValue(),
                    selected == null ? null : selected.systemCode, display(options, field.getFinalValue()),
                    field.getValueSourceType(), selected == null ? null : selected.number));
        }
        return new MergePendingApprovalDetailRespVO(requestNo, detail.getGroupNo(), detail.getBusinessName(),
                Objects.toString(detail.getModelId(), null), detail.getModelVersionNo(),
                detail.getModelName(), detail.getModelCode(), detail.getSourceCount(), detail.getSubmitReason(),
                detail.getRejectionReason(), fields, new ArrayList<>(sources.values()));
    }

    /**
     * 有对应标签时显示名称；找不到映射时保留原始值，不把空值转换为字符串。
     */
    private static String display(Map<String, String> options, String value) {
        return value == null ? null : options.getOrDefault(value, value);
    }

    /**
     * 一条来源记录在送审时的字段快照，同一来源系统可以对应多条记录。
     */
    @Value
    public static class Source {
        /**
         * 来源记录在本次快照中的序号，从 1 开始，与结果字段的 sourceNumber 对应。
         */
        int number;
        /**
         * 提供该条记录的来源系统编码。
         */
        String systemCode;
        /**
         * 来源系统的展示名称。
         */
        String systemName;
        /**
         * 字段路径到该来源候选值的映射，引用编码已按可用配置转为展示名称。
         */
        Map<String, String> values;
    }

    /**
     * 合并结果审批字段
     */
    @Value
    public static class Field {

        /**
         * 模型字段路径
         */
        String fieldPath;

        /**
         * 模型字段名称
         */
        String columnName;

        /**
         * 合并最终值
         */
        String finalValue;

        /**
         * 最终值对应的来源系统编码
         */
        String sourceSystem;

        /**
         * 最终值的展示名称，原始编码仍保留在 finalValue。
         */
        String displayValue;
        /**
         * 最终值的取值方式，其中 5 表示人工录入，6 表示系统生成。历史快照无法确认来源时为空。
         */
        String valueSourceType;
        /**
         * 最终值对应的来源记录序号；未匹配到来源版本时为空。
         */
        Integer sourceNumber;
    }
}
