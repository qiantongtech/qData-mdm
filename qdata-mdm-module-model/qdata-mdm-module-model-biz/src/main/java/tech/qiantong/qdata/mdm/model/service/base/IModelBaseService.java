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

package tech.qiantong.qdata.mdm.model.service.base;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.*;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelBaseDO;

import java.util.Collection;
import java.util.List;

/**
 * 主数据模型基本信息Service接口
 *
 * @author qdata
 * @date 2026-09-18
 */
public interface IModelBaseService extends IService<ModelBaseDO> {

    /**
     * 获得主数据模型基本信息分页列表
     *
     * @param pageReqVO 分页请求
     * @return 主数据模型基本信息分页列表
     */
    PageResult<ModelBaseDO> getModelBasePage(ModelBasePageReqVO pageReqVO);

    /**
     * 批量查询模型展示信息，包含版本和归属路径，不加载字段和子模型。
     */
    List<ModelBaseDO> getModelBaseListByIds(Collection<Long> modelIds);

    /**
     * 创建主数据模型基本信息
     *
     * @param createReqVO 主数据模型基本信息信息
     * @return 主数据模型基本信息编号
     */
    Long createModelBase(ModelBaseSaveReqVO createReqVO);

    /**
     * 保存模型定义。已发布模型提交修改审批，草稿和修订版直接保存。
     *
     * @param updateReqVO 包含模型版本、字段和子模型的修改请求
     */
    int updateModelBase(ModelBaseSaveReqVO updateReqVO);

    /**
     * 按提交时的模型版本和流程实例处理终态通知。
     */
    void finishApproval(ApprovalRespDTO approval);


    /**
     * 提交当前版本的发布审批，返回审批实例ID和待发布版本。
     */
    ModelBasePublishRespVO publishModelBase(Long modelId, ModelBasePublishReqVO publishReqVO, Long userId, String updateBy);

    /**
     * 使用同一数据连接逐个提交发布审批，返回每个模型的送审结果。
     */
    ModelBaseBatchRespVO batchPublishModelBase(ModelBaseBatchPublishReqVO request, Long userId, String userName);

    /**
     * 逐个提交已发布模型的停用审批，不在批量提交时封存版本。
     */
    ModelBaseBatchRespVO batchDisableModelBase(ModelBaseBatchReqVO request, Long userId, String userName);

    /**
     * 批量删除草稿模型，复用单模型的级联逻辑删除。
     */
    ModelBaseBatchRespVO batchRemoveModelBase(ModelBaseBatchReqVO request);


    /**
     * 提交停用审批，通过后将当前版本置为封存状态。
     */
    int disableModelBase(Long modelId, Long userId, String updateBy);

    /**
     * 删除主数据模型基本信息
     *
     * @param idList 主数据模型基本信息编号
     */
    int removeModelBase(Collection<Long> idList);

    /**
     * 获得主数据模型基本信息详情
     *
     * @param id 主数据模型基本信息编号
     * @return 主数据模型基本信息
     */
    ModelBaseDO getModelBaseById(Long id);

    /**
     * 查询模型关系图谱。
     * 传入 ID 时从指定模型开始查询；未传 ID 时按查询条件选择起始模型。
     *
     * @param reqVO 模型及关系类型查询条件
     * @return 已补齐节点展示信息和关系边的图谱
     */
    ModelRelationGraphRespVO getModelRelationGraph(ModelRelationGraphReqVO reqVO);

    /**
     * 获得全部主数据模型基本信息列表
     *
     * @return 主数据模型基本信息列表
     */
    List<ModelBaseDO> getModelBaseList();
}
