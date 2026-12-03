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

package tech.qiantong.qdata.mdm.rule.dal.mapper.ruleSurvivor;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import java.util.Collection;
import java.util.List;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleSurvivor.SurvivorMergeFieldDO;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleSurvivor.SurvivorMergeRecordDO;

/** 查询规则与有效合并记录的去重关联。 */
public interface SurvivorMergeFieldMapper extends BaseMapperX<SurvivorMergeFieldDO> {
    default List<SurvivorMergeFieldDO> selectDistinctAssociations(Collection<Long> ruleIds) {
        MPJLambdaWrapper<SurvivorMergeFieldDO> query = new MPJLambdaWrapper<>();
        // 删除标记统一使用下面的参数化条件，避免数据库方言生成重复的逻辑删除字面量。
        query.disableLogicDel().disableSubLogicDel();
        query.distinct().select(SurvivorMergeFieldDO::getSurvivorRuleId, SurvivorMergeFieldDO::getPendingId)
                .innerJoin(SurvivorMergeRecordDO.class, SurvivorMergeRecordDO::getId, SurvivorMergeFieldDO::getPendingId)
                .in(SurvivorMergeFieldDO::getSurvivorRuleId, ruleIds)
                .eq(SurvivorMergeFieldDO::getValidFlag, "1")
                .eq(SurvivorMergeFieldDO::getDelFlag, "0")
                .eq(SurvivorMergeRecordDO::getValidFlag, "1")
                .eq(SurvivorMergeRecordDO::getDelFlag, "0");
        return selectJoinList(SurvivorMergeFieldDO.class, query);
    }
}
