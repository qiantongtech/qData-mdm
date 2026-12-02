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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 整批校验结果；任意一行失败时 valid=false，不写正式数据或申请单。
 */
@Data
public class MasterChangeBatchValidateRespVO {
    private boolean valid;
    private int total;
    private int passed;
    private Map<String, String> errors = new LinkedHashMap<>();
    private List<RowResult> rows = new ArrayList<>();

    @Data
    public static class RowResult {
        private int rowNo;
        private String recordId;
        /** CREATE / UPDATE / SKIP / 生命周期动作。 */
        private String operation;
        private String message;
        private Map<String, String> errors = new LinkedHashMap<>();
    }
}
