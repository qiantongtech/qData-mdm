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

package tech.qiantong.qdata.mdm.merge.service.source;

import tech.qiantong.qdata.mdm.merge.dal.dataobject.MergeCandidateGroupMemberDO;
import tech.qiantong.qdata.mdm.merge.support.SourceSnapshot;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelColumnDO;

import java.util.List;
import java.util.Map;

/**
 * 审核与合并管理共用的固定来源快照加载服务。
 *
 * @author chentangwen
 */
public interface IMergeSourceSnapshotService {

    /**
     * 按成员编号索引快照，来源缺失或内容损坏时对应值为 null。
     *
     * @param members 成员及其固定来源版本
     * @param columns 已加载的模型字段
     * @return 按成员顺序构造的快照索引
     */
    Map<Long, SourceSnapshot> loadSnapshots(List<MergeCandidateGroupMemberDO> members, List<ModelColumnDO> columns);

    /**
     * 加载候选组的有效来源快照，缺失快照不作为可选值。
     *
     * @param groupId 候选组编号
     * @param columns 已加载的模型字段
     * @return 按成员顺序排列的有效快照
     */
    List<SourceSnapshot> loadGroupSnapshots(Long groupId, List<ModelColumnDO> columns);
}
