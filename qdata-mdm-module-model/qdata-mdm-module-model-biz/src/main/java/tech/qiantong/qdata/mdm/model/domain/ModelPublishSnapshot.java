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

package tech.qiantong.qdata.mdm.model.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import com.alibaba.fastjson2.JSONObject;

/**
 * MODEL_SNAPSHOT的完整配置载体；读取后独立复制，执行及恢复不重新读取可编辑草稿。
 */
@Data
@NoArgsConstructor
public class ModelPublishSnapshot {

    /**
     * JSON结构格式版本，不是模型业务版本
     */
    private Integer formatVersion = 1;

    /**
     * 本次整体发布的根模型ID
     */
    private Long modelId;

    /**
     * 本次根工作版本ID
     */
    private Long modelVersionId;

    /**
     * 完整根模型配置，含字段、子模型、各自版本状态、DEL_FLAG及展示配置
     */
    private JSONObject model = new JSONObject();

    /**
     * 字段关联的参考数据完整信息，按稳定ID组织
     */
    private JSONObject referenceData = new JSONObject();

    /**
     * 编码方案版本及完整配置，按稳定ID组织
     */
    private JSONObject encodingSchemes = new JSONObject();

    /**
     * 模型关联规则及版本配置，按稳定ID组织
     */
    private JSONObject rules = new JSONObject();
}

