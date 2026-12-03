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

package tech.qiantong.qdata.mdm.dist.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.dist.controller.admin.service.vo.*;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.service.DistServiceDO;
import java.util.Collection;

/**
 * 数据服务。
 *
 * @author chentangwen
 */
public interface IDistServiceService extends IService<DistServiceDO> {
    PageResult<DistServiceRespVO> getDistServicePage(DistServicePageReqVO pageReqVO);
    /**
     * 查询服务及按顺序排列的字段配置。
     */
    DistServiceRespVO getDistServiceById(Long id);
    /**
     * 新增服务及字段配置，返回服务ID。
     */
    Long createDistService(DistServiceSaveReqVO createReqVO);
    /**
     * 整体更新服务及字段配置。
     */
    int updateDistService(DistServiceSaveReqVO updateReqVO);
    /**
     * 独立修改启停状态及审计信息，不覆盖服务配置。
     */
    int updateDistServiceStatus(DistServiceStatusReqVO request);
    /**
     * 发布已启用的服务并记录发布时间及操作人。
     */
    int publishDistService(Long id, Long operatorId, String operatorName);
    /**
     * 同一事务内逻辑删除主表及全部字段配置。
     */
    int removeDistService(Collection<Long> ids);
}
