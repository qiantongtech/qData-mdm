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
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 同一次增量查询的分页结果。
 * 每条记录须包含 ID、CHANGE_TIME 及模型业务字段。
 */
@Data
public class MasterDataChangePageRespDTO {

    /** 本次查询固定的服务端截止时间；所有页面必须一致。 */
    private Date snapshotTime;

    /** 当前页主数据记录；CHANGE_TIME 使用 java.util.Date。 */
    private List<Map<String, Object>> rows;

    /** 下一页游标；为 null 或空串表示本次查询结束。 */
    private String nextCursor;
}
