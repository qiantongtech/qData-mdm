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

package tech.qiantong.qdata.mdm.model.dal.dataobject.base;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 每次申请单独保存，历史待办只读取提交时的快照。
 */
@Data
@TableName("MODEL_BASE_APPROVAL")
public class ModelApprovalDO {
    /**
     * 工作流提交后返回的实例 ID，作为本次申请的主键，区分同一模型的多次送审。
     */
    @TableId(type = IdType.INPUT)
    private String processInstanceId;
    /**
     * 送审的主模型 ID，子模型随主模型一并提交。
     */
    private Long modelId;
    /**
     * 提交时的模型版本 ID，回调时必须仍指向该版本。
     */
    private Long versionId;
    /**
     * 提交时的实际版本状态，不是列表展示的“审批中”。回调时用于识别版本状态变化。
     */
    private Long versionStatus;
    /**
     * 流程绑定的业务类型，取值见 ModelApprovalType。
     */
    private String bizType;
    /**
     * 本次申请状态。RUNNING 时阻止重复提交；FAILED 表示审批通过但业务未生效。
     */
    private String status;
    /**
     * 发布审批选定的目标数据源 ID，修改和停用申请为空。
     */
    private Long datasourceId;
    /**
     * 提交人的用户 ID，审批通过后作为模型操作人。
     */
    private Long creatorId;
    /**
     * 提交时的操作人名称，回调执行时沿用。
     */
    private String createBy;
    /**
     * 完整修改请求只在加锁处理回调时读取，不随审批详情返回。
     */
    @TableField(select = false)
    private String requestData;
    /**
     * 审批详情 JSON 快照。保存送审时的模型信息和对应操作的展示内容，不随模型后续修改而变化。
     */
    private String detailData;
}
