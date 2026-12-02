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

package tech.qiantong.qdata.mdm.ingest.dal.mapper.task;

import java.util.*;
import org.apache.ibatis.annotations.*;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.*;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.task.*;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

public interface IngestTaskMapper extends BaseMapperX<IngestTaskDO> {
    IngestTaskRespVO selectDetail(@Param("id") Long id);

    List<IngestTaskRespVO> selectPageRows(@Param("q") IngestTaskPageReqVO q);

    @Select({"<script>",
            "SELECT TASK_ID, SOURCE_FIELD_NAME, UNIQUE_KEY_FLAG, UNIQUE_KEY_ORDER ",
            "FROM INGEST_TASK_FIELD_MAPPING WHERE DEL_FLAG='0' AND TASK_ID IN ",
            "<foreach collection='taskIds' item='taskId' open='(' separator=',' close=')'>",
            "#{taskId}",
            "</foreach>",
            "ORDER BY TASK_ID, UNIQUE_KEY_ORDER",
            "</script>"})
    List<IngestTaskFieldMappingDO> selectMappingsByTaskIds(@Param("taskIds") Collection<Long> taskIds);

    @Select(
            "SELECT COUNT(1) FROM INGEST_TASK WHERE CODE=#{code} AND DEL_FLAG='0' AND ID <> COALESCE(#{id},-1)")
    long countCode(@Param("code") String code, @Param("id") Long id);

    @Select("SELECT COUNT(1) FROM SYSTEM_USER WHERE USER_ID=#{id} AND DEL_FLAG='0'")
    long countUser(@Param("id") Long id);

    @Update("UPDATE INGEST_TASK SET CODE=#{code} WHERE ID=#{id} AND DEL_FLAG='0'")
    int updateTaskCode(@Param("id") Long id, @Param("code") String code);

    @Select("SELECT * FROM INGEST_TASK_DB_CONFIG WHERE TASK_ID=#{id} AND DEL_FLAG='0'")
    IngestTaskDbConfigDO selectDb(@Param("id") Long id);

    @Select("SELECT * FROM INGEST_TASK_FILE_CONFIG WHERE TASK_ID=#{id} AND DEL_FLAG='0'")
    IngestTaskFileConfigDO selectFile(@Param("id") Long id);

    @Select("SELECT * FROM INGEST_TASK_API_CONFIG WHERE TASK_ID=#{id} AND DEL_FLAG='0'")
    IngestTaskApiConfigDO selectApi(@Param("id") Long id);

    @Select(
            "SELECT * FROM INGEST_TASK_FIELD_MAPPING WHERE TASK_ID=#{id} AND DEL_FLAG='0' ORDER BY SORT_ORDER")
    List<IngestTaskFieldMappingDO> selectMappings(@Param("id") Long id);

    @Delete("DELETE FROM INGEST_TASK_DB_CONFIG WHERE TASK_ID=#{id}")
    int deleteDb(@Param("id") Long id);

    @Delete("DELETE FROM INGEST_TASK_FILE_CONFIG WHERE TASK_ID=#{id}")
    int deleteFile(@Param("id") Long id);

    @Delete("DELETE FROM INGEST_TASK_API_CONFIG WHERE TASK_ID=#{id}")
    int deleteApi(@Param("id") Long id);

    @Delete("DELETE FROM INGEST_TASK_FIELD_MAPPING WHERE TASK_ID=#{id}")
    int deleteMappings(@Param("id") Long id);

    @Select({"<script>",
            "SELECT ID, CODE, NAME, TYPE, SOURCE_SYSTEM_ID, MODEL_ID, REMARK ",
            "FROM INGEST_TASK ",
            "WHERE ID IN ",
            "<foreach collection='taskIds' item='taskId' open='(' separator=',' close=')'>",
            "#{taskId}",
            "</foreach>",
            "</script>"})
    List<IngestTaskDO> selectByIdsForSourceData(@Param("taskIds") Collection<Long> taskIds);
}

