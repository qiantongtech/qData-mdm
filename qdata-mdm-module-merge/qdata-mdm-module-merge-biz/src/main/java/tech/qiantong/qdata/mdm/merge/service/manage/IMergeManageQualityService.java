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

package tech.qiantong.qdata.mdm.merge.service.manage;

import tech.qiantong.qdata.mdm.merge.dal.dataobject.MergePendingMasterDO;
import tech.qiantong.qdata.mdm.merge.dal.dataobject.MergePendingMasterFieldDO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelColumnDO;

import java.util.List;
import java.util.Map;

/**
 * 合并结果质量检测服务，检测与质量快照写入属于同一次管理操作。
 *
 * @author chentangwen
 */
public interface IMergeManageQualityService {

    /**
     * 执行模型约束及质量规则并保存快照，调用方须持有结果写锁和事务。
     *
     * @param pending 已锁定的当前结果
     * @param fields 本次操作已加载的结果字段
     * @param columns 本次操作已加载的模型字段
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void check(MergePendingMasterDO pending, List<MergePendingMasterFieldDO> fields,
            Map<Long, ModelColumnDO> columns, Long operatorId, String operatorName);
}
