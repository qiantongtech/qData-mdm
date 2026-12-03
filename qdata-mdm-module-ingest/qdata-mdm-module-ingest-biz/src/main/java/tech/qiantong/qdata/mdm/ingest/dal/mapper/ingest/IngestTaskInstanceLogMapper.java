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

package tech.qiantong.qdata.mdm.ingest.dal.mapper.ingest;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.ingest.IngestTaskInstanceLogDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

import java.util.List;

/**
 * 运行日志归档查询。
 */
public interface IngestTaskInstanceLogMapper extends BaseMapperX<IngestTaskInstanceLogDO> {
    /**
     * 查询实例已持久化的最大事件序号，供 Redis 序号续接和归档去重使用。
     * 历史记录没有 EVENT_SEQ 时取 ID；包含已逻辑删除日志，避免重用旧序号。
     *
     * @param runId 运行实例 ID
     * @return 最大事件序号，没有记录时返回零
     */
    @Select("SELECT COALESCE(MAX(COALESCE(EVENT_SEQ,ID)),0) FROM INGEST_TASK_INSTANCE_LOG WHERE TASK_INSTANCE_ID=#{runId}")
    long maxSequence(@Param("runId") Long runId);

    /**
     * 按排他游标查询未删除日志并按序号升序返回。
     *
     * @param runId 运行实例 ID
     * @param after 已读取的最大序号，不包含该序号对应的记录
     * @return 游标后的日志列表，返回条数由调用方分页控制
     */
    @Select("SELECT ID, TASK_INSTANCE_ID, COALESCE(EVENT_SEQ,ID) AS EVENT_SEQ, LOG_LEVEL, STAGE, MESSAGE, LOG_TIME "
            + "FROM INGEST_TASK_INSTANCE_LOG WHERE TASK_INSTANCE_ID=#{runId} AND DEL_FLAG='0' "
            + "AND COALESCE(EVENT_SEQ,ID)>#{after} ORDER BY COALESCE(EVENT_SEQ,ID)")
    List<IngestTaskInstanceLogDO> selectAfter(@Param("runId") Long runId, @Param("after") long after);
}
