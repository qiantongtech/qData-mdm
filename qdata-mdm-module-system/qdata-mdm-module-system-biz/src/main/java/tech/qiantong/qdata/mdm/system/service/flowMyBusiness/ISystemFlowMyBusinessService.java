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

package tech.qiantong.qdata.mdm.system.service.flowMyBusiness;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.system.controller.admin.flowMyBusiness.vo.SystemFlowMyBusinessRespVO;
import tech.qiantong.qdata.mdm.system.controller.admin.flowMyBusiness.vo.SystemFlowMyBusinessSaveReqVO;
import tech.qiantong.qdata.mdm.system.controller.admin.flowMyBusiness.vo.SystemFlowMyBusinessPageReqVO;
import tech.qiantong.qdata.mdm.system.dal.dataobject.flowMyBusiness.SystemFlowMyBusinessDO;
/**
 * 审批记录Service接口
 *
 * @author qdata
 * @date 2025-04-25
 */
public interface ISystemFlowMyBusinessService extends IService<SystemFlowMyBusinessDO> {

    /**
     * 获得审批记录分页列表
     *
     * @param pageReqVO 分页请求
     * @return 审批记录分页列表
     */
    PageResult<SystemFlowMyBusinessDO> getSystemFlowMyBusinessPage(SystemFlowMyBusinessPageReqVO pageReqVO);

    /**
     * 创建审批记录
     *
     * @param createReqVO 审批记录信息
     * @return 审批记录编号
     */
    Long createSystemFlowMyBusiness(SystemFlowMyBusinessSaveReqVO createReqVO);

    /**
     * 更新审批记录
     *
     * @param updateReqVO 审批记录信息
     */
    int updateSystemFlowMyBusiness(SystemFlowMyBusinessSaveReqVO updateReqVO);

    /**
     * 删除审批记录
     *
     * @param idList 审批记录编号
     */
    int removeSystemFlowMyBusiness(Collection<Long> idList);

    /**
     * 获得审批记录详情
     *
     * @param id 审批记录编号
     * @return 审批记录
     */
    SystemFlowMyBusinessDO getSystemFlowMyBusinessById(Long id);

    /**
     * 获得全部审批记录列表
     *
     * @return 审批记录列表
     */
    List<SystemFlowMyBusinessDO> getSystemFlowMyBusinessList();

    /**
     * 获得全部审批记录 Map
     *
     * @return 审批记录 Map
     */
    Map<Long, SystemFlowMyBusinessDO> getSystemFlowMyBusinessMap();

    /**
     * 导入审批记录数据
     *
     * @param importExcelList 审批记录数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importSystemFlowMyBusiness(List<SystemFlowMyBusinessRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
