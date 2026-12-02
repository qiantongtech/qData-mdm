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

package tech.qiantong.qdata.mdm.master.controller.admin.source.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 单条权威主数据的当前有效来源血缘。所有 BIGINT ID 均以字符串传输。
 */
@Data
public class MasterSourceDetailRespVO {
    private Long total;
    private List<SourceRecord> records;
    private List<FieldSource> fieldSources;

    /** 有效来源关系及关联采集版本的展示行；其中的 BIGINT ID 均为字符串。 */
    @Data
    public static class SourceRecord {
        private String relationId;
        private String sourceRecordId;
        private String sourceVersionId;
        private String sourceSystemName;
        private String sourceRecordKey;
        private String stableRecordId;
        private String relationType;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date effectiveTime;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date lastReceiveTime;
        private String modelData;
    }

    /** 当前主数据版本中一条有效的字段来源；来源 BIGINT ID 使用字符串。 */
    @Data
    public static class FieldSource {
        private String fieldPath;
        private String sourceFieldPath;
        private String sourceSystemName;
        private String sourceRecordId;
        private String sourceVersionId;
    }
}
