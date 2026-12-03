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

package tech.qiantong.qdata.mdm.dist.service.task;

import tech.qiantong.qdata.mdm.dist.controller.admin.task.vo.DistTaskInstanceRespVO;

/**
 * 分发任务执行服务。
 * 负责人工触发一次分发并返回执行结果。
 */
public interface IDistTaskExecutionService {

    /**
     * 人工执行指定的分发任务一次。
     *
     * @param taskId 分发任务 ID
     * @param operatorId 操作人 ID
     * @param operator 操作人姓名
     * @return 本次执行结果
     */
    DistTaskInstanceRespVO execute(Long taskId, Long operatorId, String operator);
}
