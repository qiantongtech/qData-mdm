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

package tech.qiantong.qdata.mdm.quality.service.qualityTask;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityTask.vo.QualityTaskPageReqVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityTask.vo.QualityTaskRespVO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityTask.vo.QualityTaskSaveReqVO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityTask.QualityTaskDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * 主数据质量任务Service接口
 *
 * @author qdata
 * @date 2026-09-22
 */
public interface IQualityTaskService extends IService<QualityTaskDO> {

    /**
     * 获得主数据质量任务分页列表
     *
     * @param pageReqVO 分页请求
     * @return 主数据质量任务分页列表
     */
    PageResult<QualityTaskDO> getQualityTaskPage(QualityTaskPageReqVO pageReqVO);

    /**
     * 创建主数据质量任务
     *
     * @param createReqVO 主数据质量任务信息
     * @return 主数据质量任务编号
     */
    Long createQualityTask(QualityTaskSaveReqVO createReqVO);

    /**
     * 更新主数据质量任务
     *
     * @param updateReqVO 主数据质量任务信息
     */
    int updateQualityTask(QualityTaskSaveReqVO updateReqVO);

    /**
     * 删除主数据质量任务
     *
     * @param idList 主数据质量任务编号
     */
    int removeQualityTask(Collection<Long> idList);

    /**
     * 获得主数据质量任务详情
     *
     * @param id 主数据质量任务编号
     * @return 主数据质量任务
     */
    QualityTaskDO getQualityTaskById(Long id);

    /**
     * 获得全部主数据质量任务列表
     *
     * @return 主数据质量任务列表
     */
    List<QualityTaskDO> getQualityTaskList();

    /**
     * 获得全部主数据质量任务 Map
     *
     * @return 主数据质量任务 Map
     */
    Map<Long, QualityTaskDO> getQualityTaskMap();


    /**
     * 导入主数据质量任务数据
     *
     * @param importExcelList 主数据质量任务数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importQualityTask(List<QualityTaskRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
