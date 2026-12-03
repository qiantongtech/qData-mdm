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

/**
 * MASTER_SOURCE_REL 来源关系及字段来源聚合查询。
 */
public interface IMasterSourceRelService {

    /**
     * 查询一条主数据关联的有效来源记录。
     *
     * @param modelId 主数据模型 ID
     * @param masterRecordId 主数据记录 ID
     * @return 来源记录及总数；无匹配时记录为空，字段来源由上层服务单独查询
     */
    MasterSourceDetailRespVO getSourceRecords(Long modelId, Long masterRecordId);

    /**
     * 查询来源关系并聚合当前版本字段来源。
     *
     * @param instanceId 模型物化实例 ID
     * @param masterDataId 稳定主数据 ID
     * @return 全部有效来源记录及当前版本字段来源
     */
    MasterSourceDetailRespVO getDetail(Long instanceId, Long masterDataId);
}
