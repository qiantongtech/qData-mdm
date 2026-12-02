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

package tech.qiantong.qdata.mdm.ingest.controller.admin.task.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.util.Date;
import lombok.Data;

/**
 * 接入任务运行实例响应对象。
 *
 * @author chentangwen
 */
@Data
public class IngestTaskRunRespVO {

    /**
     * 运行实例 ID。
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 本次运行批次号。
     */
    private String batchNo;

    /**
     * 本次实际触发方式：MANUAL 人工或 SCHEDULED 定时。
     */
    private String triggerType;

    /**
     * 运行状态：1 运行中（含排队），2 失败，4 成功。
     */
    private String status;

    /**
     * 受理时初始化，工作线程进入执行阶段时更新为执行开始时间。
     */
    private Date startTime;

    /**
     * 终态时间；为空表示尚未记录结束。
     */
    private Date endTime;

    /**
     * 累计处理总数，收尾时包含读取器跳过的空记录。
     */
    private Long totalCount;

    /**
     * 已提交到目标业务库的新增或更新记录数。
     */
    private Long successCount;

    /**
     * 进入行处理后失败的记录数；读取或配置失败不计作行失败。
     */
    private Long failureCount;

    /**
     * 读取器跳过的空记录数。
     */
    private Long skipCount;

    /**
     * 数据库增量执行的起点，首次为配置起始值，后续为上次成功位置。
     */
    private String cursorBefore;

    /**
     * 数据库增量执行后已保存的位置，失败或无新数据时保持原值。
     */
    private String cursorAfter;

    /**
     * 长度受限的运行错误摘要，完整事件通过运行日志查询。
     */
    private String errorMessage;

    /**
     * 展示耗时，单位毫秒；运行中按当前时间计算，结束后按结束时间计算。
     */
    private Long durationMillis;
}
