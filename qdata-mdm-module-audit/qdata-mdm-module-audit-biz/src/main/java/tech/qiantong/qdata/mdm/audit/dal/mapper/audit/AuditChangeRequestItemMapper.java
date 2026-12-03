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

package tech.qiantong.qdata.mdm.audit.dal.mapper.audit;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Arrays;
import java.util.List;
import tech.qiantong.qdata.mdm.audit.dal.dataobject.audit.AuditChangeRequestDO;
import tech.qiantong.qdata.mdm.audit.dal.dataobject.audit.AuditChangeRequestItemDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

/** 生命周期执行结果只读查询。 */
public interface AuditChangeRequestItemMapper extends BaseMapperX<AuditChangeRequestItemDO> {
    default List<AuditChangeRequestItemDO> selectEffectiveStatesForRecords(Long modelId, List<Long> recordIds) {
        MPJLambdaWrapper<AuditChangeRequestItemDO> query = new MPJLambdaWrapper<>();
        query.select(AuditChangeRequestItemDO::getMasterRecordId, AuditChangeRequestItemDO::getResultMasterRecordId,
                        AuditChangeRequestItemDO::getTargetStatus, AuditChangeRequestItemDO::getExecuteTime)
                .innerJoin(AuditChangeRequestDO.class, AuditChangeRequestDO::getId, AuditChangeRequestItemDO::getRequestId)
                .eq(AuditChangeRequestDO::getModelId, modelId)
                .and(condition -> condition.in(AuditChangeRequestItemDO::getMasterRecordId, recordIds)
                        .or().in(AuditChangeRequestItemDO::getResultMasterRecordId, recordIds))
                .eq(AuditChangeRequestItemDO::getExecuteStatus, "2")
                .in(AuditChangeRequestItemDO::getChangeType, Arrays.asList("FREEZE", "UNFREEZE", "INVALIDATE", "RECOVER", "ARCHIVE"))
                .eq(AuditChangeRequestItemDO::getDelFlag, "0")
                .orderByDesc(AuditChangeRequestItemDO::getExecuteTime, AuditChangeRequestItemDO::getId);
        return selectJoinList(AuditChangeRequestItemDO.class, query);
    }
    default List<AuditChangeRequestItemDO> selectExecutedLifecycleItems(Long id) {
        LambdaQueryWrapper<AuditChangeRequestItemDO> query = new LambdaQueryWrapper<AuditChangeRequestItemDO>()
                .eq(AuditChangeRequestItemDO::getDelFlag, "0")
                .in(AuditChangeRequestItemDO::getChangeType, Arrays.asList("FREEZE", "UNFREEZE", "INVALIDATE", "RECOVER", "ARCHIVE"))
                .in(AuditChangeRequestItemDO::getExecuteStatus, Arrays.asList("2", "3"));
        if (id != null) query.eq(AuditChangeRequestItemDO::getId, id);
        return selectList(query);
    }

    default List<AuditChangeRequestItemDO> selectEffectiveStates(Long modelId, Long recordId) {
        MPJLambdaWrapper<AuditChangeRequestItemDO> query = new MPJLambdaWrapper<>();
        query.select(AuditChangeRequestItemDO::getTargetStatus, AuditChangeRequestItemDO::getExecuteTime)
                .innerJoin(AuditChangeRequestDO.class, AuditChangeRequestDO::getId, AuditChangeRequestItemDO::getRequestId)
                .eq(AuditChangeRequestDO::getModelId, modelId)
                .and(condition -> condition.eq(AuditChangeRequestItemDO::getMasterRecordId, recordId)
                        .or().eq(AuditChangeRequestItemDO::getResultMasterRecordId, recordId))
                .eq(AuditChangeRequestItemDO::getExecuteStatus, "2")
                .in(AuditChangeRequestItemDO::getChangeType, Arrays.asList("FREEZE", "UNFREEZE", "INVALIDATE", "RECOVER", "ARCHIVE"))
                .eq(AuditChangeRequestItemDO::getDelFlag, "0")
                .orderByDesc(AuditChangeRequestItemDO::getExecuteTime, AuditChangeRequestItemDO::getId);
        return selectJoinList(AuditChangeRequestItemDO.class, query);
    }
}
