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
 * 一次批量请求的逐项结果，部分失败不会把已成功的模型一起回滚。
 */
@Data
public class ModelBaseBatchRespVO {
    private int successCount;
    private int failureCount;
    private List<Item> results = new ArrayList<>();

    @Data
    public static class Item {
        private Long modelId;
        private String modelName;
        private boolean success;
        private String message;
        private ModelBasePublishRespVO publishResult;
    }
}
