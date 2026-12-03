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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleQuality.QualityMergePendingDO;

/** 读取质量规则快照中关联的有效合并记录。 */
public interface QualityMergePendingMapper extends BaseMapperX<QualityMergePendingDO> {
    default PageResult<QualityMergePendingDO> selectAssociatedPage(Collection<Long> ids, PageParam page) {
        List<Long> allIds = new ArrayList<>(ids);
        LambdaQueryWrapper<QualityMergePendingDO> query = new LambdaQueryWrapper<>();
        query.select(QualityMergePendingDO::getId, QualityMergePendingDO::getModelId,
                QualityMergePendingDO::getStatus, QualityMergePendingDO::getUpdateTime)
            .eq(QualityMergePendingDO::getValidFlag, "1")
            .eq(QualityMergePendingDO::getDeleted, "0")
            .and(group -> {
                for (int start = 0; start < allIds.size(); start += 500) {
                    if (start > 0) group.or();
                    group.in(QualityMergePendingDO::getId, allIds.subList(start, Math.min(start + 500, allIds.size())));
                }
            });
        String sort = page.getOrderByColumn();
        boolean asc = "asc".equalsIgnoreCase(page.getIsAsc());
        boolean validDirection = asc || "desc".equalsIgnoreCase(page.getIsAsc());
        if (validDirection && "id".equals(sort)) {
            query.orderBy(true, asc, QualityMergePendingDO::getId);
        } else if (validDirection && ("update_time".equals(sort) || "updateTime".equals(sort))) {
            query.orderBy(true, asc, QualityMergePendingDO::getUpdateTime).orderByDesc(QualityMergePendingDO::getId);
        } else {
            query.orderByDesc(QualityMergePendingDO::getId);
        }
        return selectPage(page, query);
    }
}
