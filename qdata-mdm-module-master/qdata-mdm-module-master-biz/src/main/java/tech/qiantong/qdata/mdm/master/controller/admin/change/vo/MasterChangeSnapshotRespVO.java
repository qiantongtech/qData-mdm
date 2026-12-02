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

import java.util.List;

/**
 * 变更前后业务快照原文；不使用当前模型定义重新解释。
 */
@Data
public class MasterChangeSnapshotRespVO {
    /** 字符串传输 BIGINT 变更 ID，避免 JavaScript 丢失精度。 */
    private String id;
    /** 变更前业务快照原文。 */
    private String beforeData;
    /** 变更后业务快照原文。 */
    private String afterData;
    /** 变更前快照是否因超过长度上限而截断。 */
    private Boolean beforeTruncated;
    /** 变更后快照是否因超过长度上限而截断。 */
    private Boolean afterTruncated;
    /** 是否成功按 JSON 对象计算字段差异。 */
    private Boolean diffAvailable;
    /** 字段级差异列表。 */
    private List<FieldDiff> diffs;

    /** 一个 JSON 字段路径的变更前后值。 */
    @Data
    public static class FieldDiff {
        /** JSON 字段路径。 */
        private String fieldPath;
        /** 变更前字段值。 */
        private String beforeValue;
        /** 变更后字段值。 */
        private String afterValue;
    }
}
