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

package tech.qiantong.qdata.mdm.ingest.service.ingest;

import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataDetailRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataModelColumnRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataModelTreeRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataPageReqVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.ingest.vo.SourceDataPageRespVO;

import java.util.List;

/**
 * 来源数据服务。
 */
public interface SourceDataService {

    PageResult<SourceDataPageRespVO> getPage(SourceDataPageReqVO pageReqVO);

    /** 按固定版本读取来源数据，使用来源列表相同的展示字段。 */
    List<SourceDataPageRespVO> listByVersionIds(Long modelId, List<Long> versionIds);

    List<SourceDataModelTreeRespVO> getModelTree();

    /**
     * 查询指定已发布模型的有效业务字段定义。
     */
    List<SourceDataModelColumnRespVO> getModelColumns(Long modelId);

    SourceDataDetailRespVO getDetail(Long modelId, Long id);

    void deleteRecord(Long modelId, Long id);
}
