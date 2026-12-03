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

package tech.qiantong.qdata.mdm.merge.dal.mapper.detect;

import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mdm.merge.controller.admin.detect.vo.MergeTaskPageReqVO;

import tech.qiantong.qdata.mdm.merge.dal.dataobject.MergeDuplicateTaskInstanceDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

/**
 * 重复检测任务实例 Mapper
 *
 * @author chentangwen
 * @date 2026-09-22
 */
public interface MergeDuplicateTaskInstanceMapper extends BaseMapperX<MergeDuplicateTaskInstanceDO> {

    /** 实时日志只查询运行状态和计数，不重复加载来源及规则快照。 */
    default MergeDuplicateTaskInstanceDO selectProgress(Long instanceId) {
        return selectOne(new LambdaQueryWrapperX<MergeDuplicateTaskInstanceDO>()
                .eq(MergeDuplicateTaskInstanceDO::getId, instanceId)
                .select(MergeDuplicateTaskInstanceDO::getId, MergeDuplicateTaskInstanceDO::getTaskId,
                        MergeDuplicateTaskInstanceDO::getInstanceNo, MergeDuplicateTaskInstanceDO::getStatus,
                        MergeDuplicateTaskInstanceDO::getSourceCount, MergeDuplicateTaskInstanceDO::getGroupCount,
                        MergeDuplicateTaskInstanceDO::getSingleCount, MergeDuplicateTaskInstanceDO::getHistorySourceCount,
                        MergeDuplicateTaskInstanceDO::getStartTime, MergeDuplicateTaskInstanceDO::getEndTime,
                        MergeDuplicateTaskInstanceDO::getErrorMessage, MergeDuplicateTaskInstanceDO::getLogContent));
    }

    /** 按模型、任务和状态分页查询检测实例，根据请求决定是否查询快照字段。 */
    default PageResult<MergeDuplicateTaskInstanceDO> selectPage(MergeTaskPageReqVO reqVO) {
        LambdaQueryWrapperX<MergeDuplicateTaskInstanceDO> wrapper = new LambdaQueryWrapperX<MergeDuplicateTaskInstanceDO>();
        wrapper.eq(reqVO.getModelId() != null, MergeDuplicateTaskInstanceDO::getModelId, reqVO.getModelId())
                .eq(reqVO.getTaskId() != null, MergeDuplicateTaskInstanceDO::getTaskId, reqVO.getTaskId())
                .eq(reqVO.getStatus() != null && !reqVO.getStatus().isEmpty(), MergeDuplicateTaskInstanceDO::getStatus, reqVO.getStatus());
        applyInstanceOrder(wrapper, reqVO);
        if (!Boolean.TRUE.equals(reqVO.getIncludeSnapshot())) {
            // 普通实例列表排除规则及来源快照，避免加载大字段。
            wrapper.select(MergeDuplicateTaskInstanceDO::getId, MergeDuplicateTaskInstanceDO::getTaskId,
                    MergeDuplicateTaskInstanceDO::getInstanceNo, MergeDuplicateTaskInstanceDO::getModelId,
                    MergeDuplicateTaskInstanceDO::getModelVersionId, MergeDuplicateTaskInstanceDO::getStatus,
                    MergeDuplicateTaskInstanceDO::getSourceCount, MergeDuplicateTaskInstanceDO::getGroupCount,
                    MergeDuplicateTaskInstanceDO::getSingleCount, MergeDuplicateTaskInstanceDO::getHistorySourceCount,
                    MergeDuplicateTaskInstanceDO::getSourceSnapshotTime, MergeDuplicateTaskInstanceDO::getStartTime,
                    MergeDuplicateTaskInstanceDO::getEndTime, MergeDuplicateTaskInstanceDO::getErrorMessage,
                    MergeDuplicateTaskInstanceDO::getValidFlag);
        }
        return selectPage(reqVO, wrapper);
    }

    /** 仅允许 ID 和开始时间排序，默认按开始时间和 ID 降序。 */
    default void applyInstanceOrder(LambdaQueryWrapperX<MergeDuplicateTaskInstanceDO> wrapper, MergeTaskPageReqVO reqVO) {
        boolean asc = "asc".equalsIgnoreCase(reqVO.getIsAsc());
        String column = reqVO.getOrderByColumn();
        if ("id".equals(column)) {
            wrapper.orderBy(true, asc, MergeDuplicateTaskInstanceDO::getId);
        } else if ("start_time".equals(column)) {
            wrapper.orderBy(true, asc, MergeDuplicateTaskInstanceDO::getStartTime)
                    .orderBy(true, asc, MergeDuplicateTaskInstanceDO::getId);
        } else {
            wrapper.orderByDesc(MergeDuplicateTaskInstanceDO::getStartTime)
                    .orderByDesc(MergeDuplicateTaskInstanceDO::getId);
        }
    }
}
