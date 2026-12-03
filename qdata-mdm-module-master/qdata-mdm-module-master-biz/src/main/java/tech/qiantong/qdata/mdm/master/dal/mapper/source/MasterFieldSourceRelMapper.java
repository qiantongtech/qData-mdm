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

package tech.qiantong.qdata.mdm.master.dal.mapper.source;

import org.apache.ibatis.annotations.Param;

import tech.qiantong.qdata.mdm.master.dal.dataobject.source.MasterFieldSourceRelDO;
import tech.qiantong.qdata.mdm.master.dal.dto.source.MasterFieldSourceDTO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

import java.util.List;

/**
 * MASTER_FIELD_SOURCE_REL 字段取值来源关系 Mapper。
 */
public interface MasterFieldSourceRelMapper extends BaseMapperX<MasterFieldSourceRelDO> {

    /**
     * 查询指定主数据版本的有效字段来源，关联有效的采集记录、来源系统和采集版本。
     *
     * @param modelId 主数据模型 ID
     * @param masterRecordId 权威主数据记录 ID
     * @param masterVersionId 当前有效主数据版本 ID
     * @return 字段路径、来源字段路径、系统名称及来源记录和版本 ID；无匹配时返回空列表
     */
    List<MasterFieldSourceDTO> selectFieldSources(
            @Param("modelId") Long modelId,
            @Param("masterRecordId") Long masterRecordId,
            @Param("masterVersionId") Long masterVersionId);
}
