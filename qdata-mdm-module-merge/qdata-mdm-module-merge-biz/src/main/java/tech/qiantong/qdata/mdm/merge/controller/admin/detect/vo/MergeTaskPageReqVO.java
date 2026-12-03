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
import java.util.List;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 重复检测任务分页条件
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
public class MergeTaskPageReqVO extends PageParam {
    private Long modelId;
    private List<Long> modelIds;
    private Long taskId;
    private String status;
    /** 任务编号，模糊匹配 */
    private String keyword;
    /** 任务名称，模糊匹配 */
    private String taskName;
    /** 检测范围：1 全部待治理来源数据，2 指定范围 */
    private String scopeType;
    /** 为 true 时实例列表返回规则和来源快照 */
    private Boolean includeSnapshot;
}
