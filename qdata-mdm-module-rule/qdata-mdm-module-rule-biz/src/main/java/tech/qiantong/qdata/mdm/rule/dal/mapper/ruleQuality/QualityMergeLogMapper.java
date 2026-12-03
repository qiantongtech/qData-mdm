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

package tech.qiantong.qdata.mdm.rule.dal.mapper.ruleQuality;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import java.util.Collection;
import java.util.List;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleQuality.QualityMergeLogDO;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleQuality.QualityMergePendingDO;

/** 读取有效合并结果的质量规则快照。 */
public interface QualityMergeLogMapper extends BaseMapperX<QualityMergeLogDO> {
    default PageResult<QualityMergeLogDO> selectSnapshotPage(Long modelId, PageParam page) {
        MPJLambdaWrapper<QualityMergeLogDO> query = new MPJLambdaWrapper<>();
        query.disableLogicDel().disableSubLogicDel();
        query.select(QualityMergeLogDO::getId, QualityMergeLogDO::getPendingMasterId, QualityMergeLogDO::getRuleSnapshot)
                .innerJoin(QualityMergePendingDO.class, QualityMergePendingDO::getId, QualityMergeLogDO::getPendingMasterId)
                .eq(QualityMergePendingDO::getModelId, modelId)
                .eq(QualityMergePendingDO::getValidFlag, "1")
                .eq(QualityMergePendingDO::getDeleted, "0")
                .eq(QualityMergeLogDO::getValidFlag, "1")
                .eq(QualityMergeLogDO::getDeleted, "0")
                .orderByAsc(QualityMergeLogDO::getId);
        return selectJoinPage(page, QualityMergeLogDO.class, query);
    }
    default List<QualityMergeLogDO> selectSnapshotsByModels(Collection<Long> modelIds) {
        MPJLambdaWrapper<QualityMergeLogDO> query = new MPJLambdaWrapper<>();
        query.disableLogicDel().disableSubLogicDel();
        query.select(QualityMergeLogDO::getPendingMasterId, QualityMergeLogDO::getRuleSnapshot)
                .innerJoin(QualityMergePendingDO.class, QualityMergePendingDO::getId, QualityMergeLogDO::getPendingMasterId)
                .in(QualityMergePendingDO::getModelId, modelIds)
                .eq(QualityMergePendingDO::getValidFlag, "1")
                .eq(QualityMergePendingDO::getDeleted, "0")
                .eq(QualityMergeLogDO::getValidFlag, "1")
                .eq(QualityMergeLogDO::getDeleted, "0");
        return selectJoinList(QualityMergeLogDO.class, query);
    }
}
