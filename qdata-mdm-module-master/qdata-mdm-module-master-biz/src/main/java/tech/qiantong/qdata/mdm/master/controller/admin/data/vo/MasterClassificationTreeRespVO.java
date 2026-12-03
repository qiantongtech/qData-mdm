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

/** 分类导航和维护选项共享完整层级；节点ID与实际关联键分别返回。 */
@Data
public class MasterClassificationTreeRespVO {
    private String targetModelId;
    private String targetInstanceId;
    private String targetVersionId;
    private String revision;
    private List<Node> nodes = new ArrayList<>();

    @Data
    public static class Node {
        private String id;
        private String label;
        private String path;
        private String value;
        private String status;
        private boolean assignable;
        private List<Node> children = new ArrayList<>();
    }
}
