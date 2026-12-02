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

package tech.qiantong.qdata.mdm.master.service.data.service;

import tech.qiantong.qdata.mdm.master.data.dto.MasterDataSyncReqDTO;
import tech.qiantong.qdata.mdm.master.data.dto.MasterDataChangePageReqDTO;
import tech.qiantong.qdata.mdm.master.data.dto.MasterDataChangePageRespDTO;

import java.util.List;
import java.util.Map;

/**
 * 供其他模块查询已发布模型的权威主数据，调用方只需依赖master-api。
 * 返回正式记录的当前值，模型和物化绑定以成功发布内容为准，不返回逻辑删除记录。
 */
public interface MasterDataApi {

    /**
     * 按时间节点读取更新后的全部匹配主数据，普通和分类模型均返回平铺记录，不分页。
     * 状态由调用方指定，不传时包含生效、冻结、失效和归档；接收方须按状态决定是否可用。
     * 同一条记录只返回当前值，不返回节点之后的每次历史变更，也不包含子模型明细。
     *
     * @param request 模型ID、成功发布版本ID、必填的同步时间下界及可选状态，更新时间严格大于该时间
     * @return 全部匹配的动态字段记录，无数据时返回空集合；模型不可用或版本不一致时抛出业务异常
     */
    List<Map<String, Object>> getMasterDataSyncList(MasterDataSyncReqDTO request);

    /**
     * 按固定快照和游标分页读取主数据变更，供分发任务执行增量推送。
     *
     * @param request 模型、发布版本、起始时间和游标
     * @return 当前页记录和下一页游标
     */
    MasterDataChangePageRespDTO getMasterDataChangePage(MasterDataChangePageReqDTO request);
}
