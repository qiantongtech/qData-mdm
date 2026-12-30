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

package tech.qiantong.qdata.mdm.quality.service.qualityIssueTask;

import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskApprovalDetailRespVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskApprovalPageReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskApprovalRecordRespVO;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskStatusCountRespVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskPageReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.QualityIssueTaskSaveReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskInfo.vo.QualityIssueTaskInfoSaveReqVO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTask.QualityIssueTaskDO;

import java.util.List;
import java.util.Map;
/**
 * 问题整改任务Service接口
 *
 * @author qdata
 * @date 2026-09-23
 */
public interface IQualityIssueTaskService extends IService<QualityIssueTaskDO> {

    /**
     * 按当前用户范围查询整改任务，列表和导出共用筛选逻辑。
     *
     * @param request 模型、视角、关键词及分页条件
     * @return 保留 rows/total 的任务展示结果
     */
    PageResult<QualityIssueTaskDO> getQualityIssueTaskPage(QualityIssueTaskPageReqVO request);

    /** 按列表相同的数据范围统计所有任务状态，忽略状态和分页条件。 */
    QualityIssueTaskStatusCountRespVO getQualityIssueTaskStatusCount(QualityIssueTaskPageReqVO request);

    /**
     * 查询单个任务展示信息，同时校验当前用户访问权。
     *
     * @param id 整改任务 ID
     * @return 整改任务及其关联问题项
     */
    QualityIssueTaskDO getQualityIssueTaskDetail(Long id);

    /**
     * 创建问题整改任务
     *
     * @param createReqVO 问题整改任务信息
     * @return 问题整改任务编号
     */
    Long createQualityIssueTask(QualityIssueTaskSaveReqVO createReqVO);

    /**
     * 开始处理、完成整改或取消任务，不允许修改关联问题和负责人。
     *
     * @param updateReqVO 任务 ID、目标状态及完成说明
     * @return 成功变更的任务数
     */
    int updateQualityIssueTaskStatus(QualityIssueTaskInfoSaveReqVO updateReqVO);

    /** 批量删除尚未开始整改的任务及其下发明细。 */
    int deleteQualityIssueTasks(List<Long> ids, Long userId, String userName);

    /**
     * 根据流程结束结果更新整改任务与本次审批记录
     *
     * @param approval 流程审批结果
     */
    void finishApproval(ApprovalRespDTO approval);

    /**
     * 按流程实例查询提交时的整改审批快照
     *
     * @param id                整改任务 ID
     * @param processInstanceId 流程实例 ID
     * @param taskId            流程任务 ID，从业务入口只读查看时可为空
     * @param readOnly          是否只读查看
     * @return 整改审批快照
     */
    QualityIssueTaskApprovalDetailRespVO getApprovalDetail(Long id, String processInstanceId, String taskId, boolean readOnly);

    /**
     * 分页查询整改任务的审批记录
     *
     * @param id   整改任务 ID
     * @param page 申请编号、审批业务类型、审批状态及分页排序参数
     * @return 审批记录及当前用户的查看权限
     */
    PageResult<QualityIssueTaskApprovalRecordRespVO> getApprovalRecords(
            Long id, QualityIssueTaskApprovalPageReqVO page);

    /** 提交待审批或已驳回任务，或者撤回当前审批。 */
    int updateApprovalStatus(Long id, boolean submit, Long updaterId, String updateBy);

    /**
     * 获得问题整改任务详情
     *
     * @param id 问题整改任务编号
     * @return 问题整改任务
     */
    QualityIssueTaskDO getQualityIssueTaskById(Long id);

    /**
     * 获得当前用户可查看的问题整改任务列表
     *
     * @return 问题整改任务列表
     */
    List<QualityIssueTaskDO> getQualityIssueTaskList();

    /**
     * 获得当前用户可查看的问题整改任务 Map
     *
     * @return 问题整改任务 Map
     */
    Map<Long, QualityIssueTaskDO> getQualityIssueTaskMap();

}
