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

package tech.qiantong.qdata.mdm.master.service.source;

import tech.qiantong.qdata.mdm.master.controller.admin.source.vo.MasterSourceDetailRespVO;

import java.util.List;

/**
 * MASTER_FIELD_SOURCE_REL 字段取值来源的只读业务接口。
 */
public interface IMasterFieldSourceRelService {

    /**
     * 查询指定主数据版本的有效字段来源，并转换为来源详情页的五个展示字段。
     *
     * @param modelId 主数据模型 ID
     * @param masterRecordId 权威主数据记录 ID
     * @param masterVersionId 当前有效主数据版本 ID，由版本服务查询并校验
     * @return 字段来源列表；无匹配记录时为空列表，来源记录及版本 BIGINT ID 以字符串表示
     */
    List<MasterSourceDetailRespVO.FieldSource> getFieldSources(
            Long modelId, Long masterRecordId, Long masterVersionId);
}
