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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import tech.qiantong.qdata.mdm.audit.dal.dataobject.audit.MasterDataVersionSnapshotDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

/** 审计追溯只读使用的权威主数据版本 Mapper。 */
public interface MasterDataVersionSnapshotMapper extends BaseMapperX<MasterDataVersionSnapshotDO> {
    default List<MasterDataVersionSnapshotDO> selectOperationRelations(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return java.util.Collections.emptyList();
        return selectList(new LambdaQueryWrapper<MasterDataVersionSnapshotDO>()
                .in(MasterDataVersionSnapshotDO::getId, ids));
    }

    default Page<MasterDataVersionSnapshotDO> selectTracePage(Page<MasterDataVersionSnapshotDO> page, String order) {
        LambdaQueryWrapper<MasterDataVersionSnapshotDO> query = new LambdaQueryWrapper<>();
        if ("ascending".equals(order)) {
            query.orderByAsc(MasterDataVersionSnapshotDO::getId);
        } else if ("descending".equals(order)) {
            query.orderByDesc(MasterDataVersionSnapshotDO::getId);
        } else {
            query.orderByDesc(MasterDataVersionSnapshotDO::getGenerateTime, MasterDataVersionSnapshotDO::getId);
        }
        return selectPage(page, query);
    }
    default List<MasterDataVersionSnapshotDO> selectTraceVersions() {
        return selectList(new LambdaQueryWrapper<MasterDataVersionSnapshotDO>());
    }

    default List<MasterDataVersionSnapshotDO> selectObjectVersions(Long modelId, Long masterRecordId) {
        return selectList(new LambdaQueryWrapper<MasterDataVersionSnapshotDO>()
                .eq(MasterDataVersionSnapshotDO::getModelId, modelId)
                .eq(MasterDataVersionSnapshotDO::getMasterRecordId, masterRecordId)
                .orderByAsc(MasterDataVersionSnapshotDO::getVersionSeq, MasterDataVersionSnapshotDO::getId));
    }

    default MasterDataVersionSnapshotDO selectLatestSnapshot(Long modelId, Long masterRecordId) {
        LambdaQueryWrapper<MasterDataVersionSnapshotDO> query = new LambdaQueryWrapper<MasterDataVersionSnapshotDO>()
                .select(MasterDataVersionSnapshotDO::getModelVersionId, MasterDataVersionSnapshotDO::getSnapshotData)
                .eq(MasterDataVersionSnapshotDO::getModelId, modelId)
                .eq(MasterDataVersionSnapshotDO::getMasterRecordId, masterRecordId)
                .orderByDesc(MasterDataVersionSnapshotDO::getCurrentFlag,
                        MasterDataVersionSnapshotDO::getVersionSeq, MasterDataVersionSnapshotDO::getId);
        Page<MasterDataVersionSnapshotDO> page = selectPage(new Page<>(1, 1, false), query);
        return page.getRecords().isEmpty() ? null : page.getRecords().get(0);
    }
}
