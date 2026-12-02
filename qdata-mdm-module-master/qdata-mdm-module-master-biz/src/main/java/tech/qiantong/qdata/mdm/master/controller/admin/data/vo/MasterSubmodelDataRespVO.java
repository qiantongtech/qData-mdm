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

package tech.qiantong.qdata.mdm.master.controller.admin.data.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 单条权威主数据关联的子模型定义及子记录分页数据。
 */
@Data
public class MasterSubmodelDataRespVO {
    private List<Submodel> submodels = new ArrayList<>();
    /** 字符串传输 BIGINT，避免 JavaScript 丢失精度。 */
    private String selectedSubmodelId;
    private List<MasterColumnRespVO> columns = new ArrayList<>();
    private List<Map<String, Object>> rows = new ArrayList<>();
    private Long total = 0L;

    @Data
    public static class Submodel {
        /** 字符串传输 BIGINT，避免 JavaScript 丢失精度。 */
        private String id;
        private String code;
        private String name;
        private String instanceId;
        private Long recordCount;
        /** 是否已经登记可用的子模型物化实例。 */
        private Boolean materialized;
        /** 物化表结构是否满足子数据查询契约。 */
        private Boolean available;
        /** 未物化或结构不可用时的明确原因。 */
        private String message;
    }
}
