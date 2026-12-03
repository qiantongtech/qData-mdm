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

import java.util.Date;

/**
 * 重复检测执行实例
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
public class MergeInstanceRespVO {
    private Long id;
    private Long taskId;
    private String instanceNo;
    private Long modelId;
    private Long modelVersionId;
    private String status;
    private Long sourceCount;
    private Long groupCount;
    private Long singleCount;
    private Long historySourceCount;
    private Date sourceSnapshotTime;
    private Date startTime;
    private Date endTime;
    private String errorMessage;
    private String validFlag;
    private String matchRuleSnapshot;
    private String sourceDataSnapshot;
}