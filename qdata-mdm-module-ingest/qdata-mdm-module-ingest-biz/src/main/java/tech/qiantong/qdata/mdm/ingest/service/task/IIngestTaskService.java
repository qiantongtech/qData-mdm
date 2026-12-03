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

package tech.qiantong.qdata.mdm.ingest.service.task;

import tech.qiantong.qdata.mdm.common.core.page.PageParam;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestModelFieldRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestTaskPageReqVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestTaskRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestTaskRunRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestTaskSaveReqVO;

import java.util.Collection;
import java.util.List;

/**
 * 接入任务
 *
 * @author chentangwen
 * @date 2026-09-15
 */
public interface IIngestTaskService {

    /**
     * 获得接入任务分页列表。
     *
     * @param req 分页及筛选条件
     * @return 接入任务分页列表
     */
    PageResult<IngestTaskRespVO> page(IngestTaskPageReqVO req);

    /**
     * 获得接入任务详情及其类型配置。
     *
     * @param id 接入任务编号
     * @return 接入任务详情
     */
    IngestTaskRespVO detail(Long id);

    /**
     * 获得接入任务运行记录分页列表。
     *
     * @param id 接入任务编号
     * @param req 分页参数
     * @return 运行记录分页列表
     */
    PageResult<IngestTaskRunRespVO> runs(Long id, PageParam req);

    /**
     * 提交接入任务，后台执行，运行记录接口提供实时结果。
     *
     * @param id 接入任务编号
     * @param operator 操作人
     * @return 已受理的运行实例
     */
    IngestTaskRunRespVO execute(Long id, String operator);

    /**
     * 工作线程执行前读取并校验当前任务配置。
     *
     * @param id 接入任务编号
     * @return 校验通过的完整任务配置
     */
    IngestTaskRespVO prepareExecution(Long id);

    /**
     * 创建接入任务。
     *
     * @param req 接入任务信息
     * @return 接入任务编号
     */
    Long create(IngestTaskSaveReqVO req);

    /**
     * 更新接入任务。
     *
     * @param req 接入任务信息
     * @return 更新行数
     */
    int update(IngestTaskSaveReqVO req);

    /**
     * 复制接入任务。
     *
     * @param id 被复制的任务编号
     * @param operator 操作人
     * @return 新任务编号
     */
    Long copy(Long id, String operator);

    /**
     * 修改任务启用状态；停用任务时一并关闭调度，重新启用任务不会自动开启调度。
     *
     * @param id 接入任务编号
     * @param status 目标状态
     * @param operator 操作人
     * @return 更新行数
     */
    int changeStatus(Long id, String status, String operator);

    /**
     * 独立启用或暂停定时调度，提交后按最新配置同步 Quartz 作业。
     * 只有已启用且配置了有效 Cron 的定时任务才能开启调度。
     *
     * @param id 接入任务编号
     * @param status 调度状态，1 表示启用，0 表示暂停
     * @param operator 操作人
     * @return 更新行数
     */
    int changeScheduleStatus(Long id, String status, String operator);

    /**
     * 批量逻辑删除接入任务；排队或执行中的任务不允许删除。
     * 删除提交后逐条清理调度，失败项由后台校正重试。
     *
     * @param ids 接入任务编号集合
     * @return 删除行数
     */
    int remove(Collection<Long> ids);

    /**
     * 获得模型业务字段列表。
     *
     * @param modelId 模型编号
     * @return 模型字段列表
     */
    List<IngestModelFieldRespVO> modelFields(Long modelId);

}
