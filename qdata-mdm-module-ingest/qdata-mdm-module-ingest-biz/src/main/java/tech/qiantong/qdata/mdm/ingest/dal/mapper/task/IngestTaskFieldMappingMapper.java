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

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.task.IngestTaskFieldMappingDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

import java.util.Collection;
import java.util.List;

public interface IngestTaskFieldMappingMapper extends BaseMapperX<IngestTaskFieldMappingDO> {
    @Select({"<script>",
            "SELECT ID, TASK_ID, SOURCE_FIELD_NAME, TARGET_FIELD_ID, TRANSFORM_TYPE, TRANSFORM_CONFIG, DEL_FLAG ",
            "FROM INGEST_TASK_FIELD_MAPPING WHERE DEL_FLAG = '0' AND TASK_ID IN ",
            "<foreach collection='taskIds' item='taskId' open='(' separator=',' close=')'>#{taskId}</foreach>",
            "</script>"})
    List<IngestTaskFieldMappingDO> selectByTaskIdsForSourceData(@Param("taskIds") Collection<Long> taskIds);
}
