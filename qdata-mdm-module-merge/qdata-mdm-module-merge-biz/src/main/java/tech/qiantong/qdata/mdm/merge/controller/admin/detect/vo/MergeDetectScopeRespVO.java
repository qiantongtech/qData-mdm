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

package tech.qiantong.qdata.mdm.merge.controller.admin.detect.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 重复检测范围预览
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
public class MergeDetectScopeRespVO {
    private List<Option> systems = new ArrayList<Option>();
    private Long count;
    private List<PreviewRecord> records = new ArrayList<PreviewRecord>();

    /**
     * 可选来源系统
     */
    @Data
    public static class Option {
        private Long id;
        private String name;
    }

    /**
     * 待检测来源数据预览记录。
     */
    @Data
    public static class PreviewRecord {
        private Long sourceRecordId;
        private String sourceRecordKey;
        private String systemCode;
        private String systemName;
        private Date receiveTime;
        private String modelData;
    }
}
