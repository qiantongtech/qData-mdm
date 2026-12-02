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

package tech.qiantong.qdata.mdm.ingest.dal.mapper.source;

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceDatasourceRelDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

import java.util.Collection;
import java.util.List;

/**
 * 来源系统与数据源关系
 *
 * @author chentangwen
 * @date 2026-09-15
 */
public interface IngestSourceDatasourceRelMapper extends BaseMapperX<IngestSourceDatasourceRelDO> {

    /**
     * 查询来源系统下被接入任务实际使用的数据源。
     *
     * @param sourceId 来源系统 ID
     * @return 被使用的数据源 ID
     */
    List<Long> selectUsedDatasourceIds(Long sourceId);

    /**
     * 批量查询来源系统与数据源的有效关联。
     *
     * @param ids 来源系统 ID
     * @return 关联关系列表
     */
    List<IngestSourceDatasourceRelDO> selectBySourceIds(@Param("ids") Collection<Long> ids);

    /**
     * 删除单个来源系统的全部数据源关联。
     *
     * @param sourceId 来源系统 ID
     * @return 删除行数
     */
    int deleteBySourceId(Long sourceId);

    /**
     * 批量删除来源系统的数据源关联。
     *
     * @param ids 来源系统 ID
     * @return 删除行数
     */
    int deleteBySourceIds(@Param("ids") Collection<Long> ids);

    /**
     * 按关联主键物理删除移除、失效或重复的关联，保留未变化关联的创建信息。
     *
     * @param ids 非空关联主键集合
     * @return 删除行数
     */
    int deleteRelationsByIds(@Param("ids") Collection<Long> ids);
}
