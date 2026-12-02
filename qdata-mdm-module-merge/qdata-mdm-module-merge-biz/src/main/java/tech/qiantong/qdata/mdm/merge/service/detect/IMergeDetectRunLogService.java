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

import tech.qiantong.qdata.mdm.merge.controller.admin.detect.vo.MergeDetectRunLogRespVO;
import tech.qiantong.qdata.mdm.merge.dal.dataobject.MergeDuplicateTaskInstanceDO;

/**
 * 重复检测实时过程日志，Redis 暂存，执行结束时归档到原实例。
 *
 * @author chentangwen
 */
public interface IMergeDetectRunLogService {
    /**
     * 原子暂存阶段事件及进度；日志失败不得阻止实例收尾。
     */
    void publish(MergeDuplicateTaskInstanceDO instance, String level, String stage, String message);

    /**
     * 将完整日志和结束事件写入传入实例，由调用方与终态一起保存。
     */
    void archive(MergeDuplicateTaskInstanceDO instance, String level, String stage, String message);

    /**
     * 终态与日志已提交后清理实时缓存，失败时由缓存过期兜底。
     */
    void clear(Long instanceId);

    /**
     * 校验任务与实例归属，增量读取过程事件及最新进度。
     */
    MergeDetectRunLogRespVO read(Long taskId, Long instanceId, long afterSeq);
}
