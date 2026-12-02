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

package tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo;

import lombok.Data;

import java.util.List;

/**
 * 来源数据页面的主数据域、模型目录和模型树节点响应对象。
 *
 * @author chentangwen
 */
@Data
public class SourceDataModelTreeRespVO {

    /**
     * 前端树节点唯一标识。
     */
    private String id;

    /**
     * 节点显示名称。
     */
    private String label;

    /**
     * 节点类型：project（主数据域）、layer（模型目录）、model（主数据模型）。
     */
    private String type;

    /**
     * 节点编码。
     */
    private String code;

    /**
     * 叶子节点对应的 MODEL_BASE.ID；非模型节点为空。
     */
    private Long modelId;

    /**
     * 当前模型下未删除来源记录的最新版本数量；非模型节点为空。
     */
    private Long count;

    /**
     * 子节点。
     */
    private List<SourceDataModelTreeRespVO> children;
}
