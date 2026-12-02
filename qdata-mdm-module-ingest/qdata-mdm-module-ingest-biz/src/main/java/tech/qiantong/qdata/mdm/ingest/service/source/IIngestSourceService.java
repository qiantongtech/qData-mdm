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

package tech.qiantong.qdata.mdm.ingest.service.source;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourcePageReqVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourceRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourceSaveReqVO;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceDO;

import java.util.Collection;

/**
 * 来源系统
 *
 * @author chentangwen
 * @date 2026-09-15
 */
public interface IIngestSourceService extends IService<IngestSourceDO> {

    /**
     * 获得来源系统分页列表。
     *
     * @param pageReqVO 分页及筛选条件
     * @return 来源系统分页列表
     */
    PageResult<IngestSourceRespVO> getIngestSourcePage(IngestSourcePageReqVO pageReqVO);

    /**
     * 获得来源系统详情。
     *
     * @param id 来源系统编号
     * @return 来源系统详情
     */
    IngestSourceRespVO getIngestSource(Long id);

    /**
     * 创建来源系统。
     *
     * @param createReqVO 来源系统信息
     * @return 来源系统编号
     */
    Long createIngestSource(IngestSourceSaveReqVO createReqVO);

    /**
     * 更新来源系统。
     *
     * @param updateReqVO 来源系统信息
     * @return 更新行数
     */
    int updateIngestSource(IngestSourceSaveReqVO updateReqVO);

    /**
     * 删除来源系统。
     *
     * @param idList 来源系统编号集合
     * @return 删除行数
     */
    int removeIngestSource(Collection<Long> idList);
}
