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

import java.util.List;
import java.util.Map;

/**
 * 单条正式主数据详情，字段随模型动态变化。
 */
@Data
public class MasterDataDetailRespVO {
    /** 详情标题使用模型唯一名称字段，而非假定第一个业务字段。 */
    private String recordName;
    private List<MasterColumnRespVO> businessColumns;
    private List<MasterColumnRespVO> systemColumns;
    /** 兼容已有详情调用方。 */
    private List<MasterColumnRespVO> columns;
    private Map<String, Object> row;
}
