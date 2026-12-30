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

package tech.qiantong.qdata.mdm.master.service.data;

import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterModelRespDTO;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.*;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataConnectionProvider.RequestContext;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 动态主数据查询业务接口。
 */
public interface IMasterDataService {

    /**
     * 查询主数据或子模型分页数据。
     *
     * @param instanceId 模型物化实例 ID
     * @param req        查询参数
     * @return 当前模型版本的分页记录和统计信息
     */
    MasterDataRespVO getData(Long instanceId, MasterDataPageReqVO req);

    /**
     * 读取时间节点之后的全部匹配主数据，不分页，不补充管理页面统计、审批和创建人信息。
     *
     * @param instanceId     当前成功发布实例ID
     * @param modelId        主模型ID
     * @param modelVersionId 当前成功发布版本ID
     * @param updatedAfter   已由公共API校验的非空时间下界；更新时间为空时使用创建时间
     * @param status         已由公共API校验的生命周期状态，不传或空字符串时包含全部状态，不包含逻辑删除记录
     * @return 当前值的平铺记录，不含子模型明细
     */
    List<Map<String, Object>> getSyncData(Long instanceId, Long modelId, Long modelVersionId, Date updatedAfter, String status);

    /**
     * 查询分类模型完整筛选结果，供树形表格按 ID/CATEGORY_ID 组树，不进行行分页。
     */
    MasterDataRespVO getCategoryData(Long instanceId, MasterDataPageReqVO req);

    /**
     * 只查询当前已发布模型关联的来源系统，不读取业务物理表。
     */
    List<MasterSourceSystemRespVO> getSourceSystems(Long instanceId, Long modelId);

    /**
     * 查询正式主数据详情，并校验记录所属的物化实例。
     *
     * @param instanceId   模型物化实例 ID
     * @param masterDataId 稳定主数据 ID
     * @param modelId      当前页面的主模型ID，直接定位并核对发布实例
     * @return 主数据详情及字段定义
     */
    MasterDataDetailRespVO getDetail(Long instanceId, Long masterDataId, Long modelId);

    /**
     * 查询业务记录并校验物化实例归属，不加载页面扩展信息。
     *
     * @param instanceId   模型物化实例 ID
     * @param masterDataId 稳定主数据 ID
     * @return 动态字段值，日期和 ID 格式与现有维护快照保持一致
     */
    Map<String, Object> getRecord(Long instanceId, Long masterDataId);

    /**
     * 按成功发布的字段映射批量读取，保留与单条维护相同的快照格式和重复记录检测能力。
     *
     * @param context 调用方创建并负责关闭的查询上下文，同一请求内复用目标数据源连接
     * @param model 本次维护所用的已发布模型及物理字段映射
     * @param recordIds 待校验的稳定主数据 ID 集合
     * @return 与单条维护格式一致的记录列表，保留重复行供调用方校验
     */
    List<Map<String, Object>> getRecords(RequestContext context, MasterModelRespDTO model, Set<Long> recordIds);

    /**
     * 查询分类模型树。
     *
     * @param instanceId 模型物化实例 ID
     * @return 查询结果集合
     */
    List<MasterTreeNodeRespVO> getTree(Long instanceId);

    /**
     * 查询分类节点及其后代主数据 ID。
     *
     * @param instanceId 模型物化实例 ID
     * @param treeId     分类节点 ID
     * @return 查询结果集合
     */
    Set<Long> getCategoryDescendantIds(Long instanceId, String treeId);
}
