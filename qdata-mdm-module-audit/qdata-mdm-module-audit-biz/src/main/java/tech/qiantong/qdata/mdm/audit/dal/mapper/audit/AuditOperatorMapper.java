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
import java.util.Collection;
import java.util.List;
import tech.qiantong.qdata.mdm.audit.dal.dataobject.audit.AuditOperatorDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

/** 操作审计使用的用户联系方式只读查询。 */
public interface AuditOperatorMapper extends BaseMapperX<AuditOperatorDO> {
    default List<AuditOperatorDO> selectCurrentPhones(Collection<Long> userIds) {
        return selectList(new LambdaQueryWrapper<AuditOperatorDO>()
                .select(AuditOperatorDO::getUserId, AuditOperatorDO::getPhoneNumber)
                .in(AuditOperatorDO::getUserId, userIds)
                .eq(AuditOperatorDO::getDelFlag, "0"));
    }
}
