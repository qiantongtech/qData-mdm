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

package tech.qiantong.qdata.mdm.master.service.data;

import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterDataPageReqVO;

import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

/**
 * 动态主数据导出业务接口。
 */
public interface IMasterDataExportService {

    /**
     * 按当前筛选条件导出主数据。
     *
     * @param response 用于写入导出文件的 HTTP 响应
     * @param instanceId 模型物化实例 ID
     * @param filter 导出筛选条件
     */
    void export(HttpServletResponse response, Long instanceId,
                       MasterDataPageReqVO filter) throws IOException;
}
