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
import java.util.List;
import tech.qiantong.qdata.mdm.audit.dal.dataobject.audit.AuditModelColumnDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

/** 审计追溯模型字段只读查询。 */
public interface AuditModelColumnMapper extends BaseMapperX<AuditModelColumnDO> {
    /** 仅在模型发布快照缺失时读取当前模型的名称和编码字段配置。 */
    default List<AuditModelColumnDO> selectIdentityColumns(Long modelId) {
        return selectList(new LambdaQueryWrapper<AuditModelColumnDO>()
                .select(AuditModelColumnDO::getCode, AuditModelColumnDO::getNameFlag,
                        AuditModelColumnDO::getEncodingMode, AuditModelColumnDO::getEncodingVersionId)
                .eq(AuditModelColumnDO::getModelId, modelId)
                .eq(AuditModelColumnDO::getDelFlag, "0")
                .orderByAsc(AuditModelColumnDO::getId));
    }

    default List<AuditModelColumnDO> selectForModels(List<Long> modelIds) {
        return selectList(new LambdaQueryWrapper<AuditModelColumnDO>()
                .in(AuditModelColumnDO::getModelId, modelIds)
                .eq(AuditModelColumnDO::getDelFlag, "0")
                .orderByAsc(AuditModelColumnDO::getId));
    }
    default List<AuditModelColumnDO> selectNameColumns(Long modelId) {
        return selectList(new LambdaQueryWrapper<AuditModelColumnDO>()
                .select(AuditModelColumnDO::getCode)
                .eq(AuditModelColumnDO::getModelId, modelId)
                .eq(AuditModelColumnDO::getNameFlag, "1")
                .eq(AuditModelColumnDO::getDelFlag, "0")
                .orderByAsc(AuditModelColumnDO::getId));
    }

    default List<AuditModelColumnDO> selectLabels(Long modelId) {
        return selectList(new LambdaQueryWrapper<AuditModelColumnDO>()
                .select(AuditModelColumnDO::getCode, AuditModelColumnDO::getName)
                .eq(AuditModelColumnDO::getModelId, modelId)
                .eq(AuditModelColumnDO::getDelFlag, "0"));
    }
}
