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

package tech.qiantong.qdata.mdm.ingest.dal.dataobject.ingest;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 接入任务运行日志实体，对应表 {@code INGEST_TASK_INSTANCE_LOG}。
 *
 * @author chentangwen
 */
@Data
@TableName("INGEST_TASK_INSTANCE_LOG")
public class IngestTaskInstanceLogDO {

    /**
     * 运行日志主键 ID。
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属运行实例 ID。
     */
    private Long taskInstanceId;

    /**
     * 运行实例内递增的事件序号，用于日志归档去重和增量读取。
     */
    private Long eventSeq;

    /**
     * 日志级别。
     */
    private String logLevel;

    /**
     * 日志所属执行阶段。
     */
    private String stage;

    /**
     * 日志内容。
     */
    private String message;

    /**
     * 日志事件发生时间。
     */
    private Date logTime;
}
