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

import java.util.Date;
import lombok.Data;

/**
 * 接入任务文件来源配置对象。
 *
 * @author chentangwen
 */
@Data
public class IngestTaskFileConfigVO {

    /**
     * 文件类型：CSV、XLS 或 XLSX。
     */
    private String fileType;

    /**
     * 来源文件名称。
     */
    private String fileName;

    /**
     * 来源文件路径或令牌；配置文件来源时优先使用该字段。
     */
    private String filePath;

    /**
     * 文件大小，单位：字节。
     */
    private Long fileSize;

    /**
     * 文件上传时间。
     */
    private Date uploadTime;

    /**
     * 上传文件令牌，filePath 未配置时使用该值定位文件。
     */
    private String fileToken;
}
