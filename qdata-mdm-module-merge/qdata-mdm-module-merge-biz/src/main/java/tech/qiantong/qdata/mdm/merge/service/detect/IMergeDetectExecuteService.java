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

package tech.qiantong.qdata.mdm.merge.service.detect;

import tech.qiantong.qdata.mdm.merge.dal.dataobject.MergeDuplicateTaskDO;
import tech.qiantong.qdata.mdm.merge.domain.detect.MergeDetectContextBO;

/**
 * 重复检测执行入口。
 *
 * @author chentangwen
 */
public interface IMergeDetectExecuteService {

    /**
     * 保存运行实例并在事务提交后异步检测，调用方必须在事务内持有任务行锁。
     *
     * @param task 已锁定的有效任务
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     * @return 运行实例编号
     */
    Long execute(MergeDuplicateTaskDO task, Long operatorId, String operatorName);

    /** 使用已校验的固定数据创建实例，事务提交后异步执行。 */
    Long executePrepared(MergeDuplicateTaskDO task, MergeDetectContextBO context,
                         Long operatorId, String operatorName);
}
