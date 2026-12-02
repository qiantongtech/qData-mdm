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

import tech.qiantong.qdata.mdm.merge.domain.source.MergeSourceRecordBO;
import java.util.Collection;
import java.util.List;

/** 融合来源实体行读取与治理状态维护。 */
public interface IMergeSourceTableService {
    /**
     * 读取模型已发布来源实体表中的记录。
     * @param modelId 所属主数据模型编号
     * @param ids 为 null 时读取每个来源的最新版本；空集合返回空列表，其余读取指定实体行版本
     * @return 未删除的来源记录
     */
    List<MergeSourceRecordBO> load(Long modelId, Collection<Long> ids);
    /**
     * 在当前写事务使用的目标连接中锁定指定实体行。
     * @param modelId 所属主数据模型编号
     * @param id 来源实体行主键，即固定采集版本编号
     * @return 来源记录，不存在或已删除时返回 null
     */
    MergeSourceRecordBO lock(Long modelId, Long id);
    /**
     * 按预期治理状态批量变更实体行。
     * @param modelId 所属主数据模型编号
     * @param ids 非空集合对象；空集合不执行更新
     * @param expected 更新前必须满足的治理状态
     * @param status 目标治理状态
     */
    void transition(Long modelId, Collection<Long> ids, String expected, String status);
}
