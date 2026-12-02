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

import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestModelFieldRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo.IngestTaskRespVO;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.ingest.IngestTaskInstanceDO;

import java.util.List;

/**
 * 接入任务执行接口，负责来源记录处理、实体来源表写入和运行统计。
 *
 * @author chentangwen
 */
public interface IIngestTaskExecuteService {

    /**
     * 执行已受理的实例，逐行转换和写入来源数据，并发布阶段日志及进度。
     *
     * @param task 已通过执行校验的任务配置
     * @param fields 目标模型业务字段
     * @param instance 统一提交入口创建并取得占用的实例
     */
    void execute(IngestTaskRespVO task, List<IngestModelFieldRespVO> fields, IngestTaskInstanceDO instance);
}
