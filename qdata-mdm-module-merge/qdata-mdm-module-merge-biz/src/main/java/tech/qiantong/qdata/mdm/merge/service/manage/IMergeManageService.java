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

package tech.qiantong.qdata.mdm.merge.service.manage;

import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergeFieldAdjustReqVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingActionReqVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingApprovalRecordRespVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingDetailRespVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingLogPageReqVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingPageReqVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.MergePendingRespVO;

/**
 * 合并管理
 *
 * @author chentangwen
 * @date 2026-09-22
 */
public interface IMergeManageService {

    /**
     * 分页查询待处理合并结果。
     * @param reqVO 分页及状态筛选条件
     * @return 待处理结果分页列表
     */
    PageResult<MergePendingRespVO> page(MergePendingPageReqVO reqVO);

    /**
     * 查询待处理合并结果详情。
     * @param pendingId 待处理结果编号
     * @return 结果详情
     */
    MergePendingDetailRespVO detail(Long pendingId);

    /**
     * 查询指定待合并结果的审批与流转记录。
     *
     * @param pendingId 待合并结果编号
     * @param reqVO 分页参数
     * @return 审批与流转记录分页数据
     */
    PageResult<MergePendingApprovalRecordRespVO> approvalRecords(
            Long pendingId, MergePendingLogPageReqVO reqVO);

    /**
     * 调整待处理结果字段。
     * @param reqVO 字段调整参数
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void adjust(MergeFieldAdjustReqVO reqVO, Long operatorId, String operatorName);

    /**
     * 确认合并结果并触发质量检测。
     * @param reqVO 确认参数
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void confirm(MergePendingActionReqVO reqVO, Long operatorId, String operatorName);

    /**
     * 重新执行质量检测。
     * @param reqVO 复检参数
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void recheck(MergePendingActionReqVO reqVO, Long operatorId, String operatorName);

    /**
     * 提交质量通过的合并结果。
     * @param reqVO 提交参数
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void submit(MergePendingActionReqVO reqVO, Long operatorId, String operatorName);

    /**
     * 按流程实例回写审批终态，通过时创建主数据维护申请。
     * @param approval 流程结束通知
     */
    void finishApproval(ApprovalRespDTO approval);

    /**
     * 撤回审批中的合并结果。
     * @param reqVO 撤回参数
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void withdraw(MergePendingActionReqVO reqVO, Long operatorId, String operatorName);

    /**
     * 取消审批中的合并结果。
     * @param reqVO 取消参数
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void cancel(MergePendingActionReqVO reqVO, Long operatorId, String operatorName);

    /**
     * 重新提交合并结果。
     * @param reqVO 提交参数
     * @param operatorId 操作人编号
     * @param operatorName 操作人名称
     */
    void resubmit(MergePendingActionReqVO reqVO, Long operatorId, String operatorName);
}
