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

import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.ingest.IngestTaskInstanceDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

import java.util.List;

/**
 * 接入任务历史运行记录查询。
 */
public interface IngestTaskInstanceMapper extends BaseMapperX<IngestTaskInstanceDO> {

    /**
     * 锁定未逻辑删除的实例行，串行化多节点对同一实例的日志归档。
     *
     * @param runId 运行实例 ID
     * @return 运行实例；不存在或已逻辑删除时为空
     */
    @Select("SELECT * FROM INGEST_TASK_INSTANCE WHERE ID=#{runId} AND DEL_FLAG='0' FOR UPDATE")
    @Options(timeout = 5)
    IngestTaskInstanceDO lockRun(@Param("runId") Long runId);

    /**
     * 按开始时间和实例 ID 倒序查询未删除的运行记录。
     *
     * @param taskId 所属接入任务 ID
     * @return 运行记录列表，分页由调用方配置
     */
    @Select("SELECT * FROM INGEST_TASK_INSTANCE WHERE TASK_ID=#{taskId} AND DEL_FLAG='0' "
            + "ORDER BY START_TIME DESC, ID DESC")
    List<IngestTaskInstanceDO> selectByTaskId(@Param("taskId") Long taskId);
}
