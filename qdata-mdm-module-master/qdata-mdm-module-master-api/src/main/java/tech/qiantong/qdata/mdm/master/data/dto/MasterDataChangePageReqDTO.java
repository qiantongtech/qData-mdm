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

package tech.qiantong.qdata.mdm.master.data.dto;

import java.util.Date;
import lombok.Data;

/**
 * 分发模块读取主数据变更的分页条件。
 * 首次请求传起始时间，后续请求沿用同一条件并携带上页游标。
 */
@Data
public class MasterDataChangePageReqDTO {

    /** 已成功发布的主数据模型 ID。 */
    private Long modelId;

    /** 已成功发布的模型版本 ID。 */
    private Long modelVersionId;

    /** 只返回变更时间严格晚于该时间的记录。 */
    private Date sinceTime;

    /** 每页记录数，分发侧固定为 100。 */
    private Integer pageSize;

    /** 上页返回的游标；第一页不传。 */
    private String cursor;
}
