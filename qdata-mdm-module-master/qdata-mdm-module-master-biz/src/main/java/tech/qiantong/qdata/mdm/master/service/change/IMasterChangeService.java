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

package tech.qiantong.qdata.mdm.master.service.change;

import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangePageReqVO;
import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangeRespVO;
import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangeSnapshotRespVO;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;

/**
 * MASTER_CHANGE 已生效业务变更历史的只读接口。
 */
public interface IMasterChangeService {

    /**
     * 查询单条主数据已生效的业务变更记录，不读取业务快照大字段。
     *
     * @param instanceId 可用模型实例 ID
     * @param masterDataId 权威主数据记录 ID
     * @param reqVO 分页及排序参数
     * @return 变更记录总数与当前页数据
     */
    PageResult<MasterChangeRespVO> getPage(Long instanceId, Long masterDataId,
                                           MasterChangePageReqVO reqVO);

    /**
     * 查询一条已生效变更的前后业务快照，并在可行时计算 JSON 字段差异。
     *
     * @param instanceId 可用模型实例 ID
     * @param masterDataId 权威主数据记录 ID
     * @param changeId 变更记录 ID
     * @return 原始快照、截断标志与字段差异
     */
    MasterChangeSnapshotRespVO getSnapshot(Long instanceId, Long masterDataId, Long changeId);
}
