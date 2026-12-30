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

package tech.qiantong.qdata.mdm.model.dal.mapper.base;

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelApprovalRecordRespVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelApprovalDO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

import java.util.List;

/**
 * 主数据模型审批记录 Mapper 接口。
 */
public interface ModelApprovalMapper extends BaseMapperX<ModelApprovalDO> {

    /**
     * 按提交时间倒序查询模型审批摘要，不加载申请快照。
     */
    List<ModelApprovalRecordRespVO> selectRecords(@Param("modelId") Long modelId);

    /**
     * 同一主模型的保存、提交和删除使用同一把行锁，跨业务类型也不能并发提交。
     */
    Long lockModel(@Param("id") Long id);

    /**
     * 统计模型修改、发布和停用中尚未结束的审批。
     */
    int countRunning(@Param("id") Long id);

    /**
     * 锁定流程实例对应的申请，供审批回调读取完整修改请求。
     */
    ModelApprovalDO lockApproval(@Param("instanceId") String instanceId);

    /**
     * 仅更新审批中的申请，防止重复回调覆盖已结束的状态。
     */
    int finish(@Param("instanceId") String instanceId, @Param("status") String status);

    /**
     * 查询未删除且启用的数据源名称。
     */
    String selectDatasourceName(@Param("id") Long id);

    /**
     * 查询数据源类型，用于发布审批详情展示数据连接图标；历史快照允许读取已停用或逻辑删除的连接类型。
     */
    String selectDatasourceType(@Param("id") Long id);
}
