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

package tech.qiantong.qdata.mdm.auth.service;

import tech.qiantong.qdata.mdm.auth.api.dataauthorization.dto.DataAuthorizationSaveReqDTO;
import tech.qiantong.qdata.mdm.auth.controller.admin.authorization.vo.DataAuthorizationPageReqVO;
import tech.qiantong.qdata.mdm.auth.controller.admin.authorization.vo.BatchAuthorizationResultVO;
import tech.qiantong.qdata.mdm.auth.controller.admin.authorization.vo.DataAuthorizationRespVO;
import tech.qiantong.qdata.mdm.auth.dal.dataobject.AuthGrantDO;
import tech.qiantong.qdata.mdm.auth.dal.dataobject.AuthGrantFieldDO;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;

import java.util.List;

/**
 * 数据授权 Service 接口。
 */
public interface DataAuthorizationService {

    /**
     * 新增或修改数据授权；请求包含授权编号时修改已有授权。
     *
     * @param request 数据授权信息
     * @return 授权编号
     */
    Long save(DataAuthorizationSaveReqDTO request);

    /**
     * 批量新增数据授权。
     *
     * @param request 批量授权信息
     * @return 批量授权结果
     */
    BatchAuthorizationResultVO saveBatch(DataAuthorizationSaveReqDTO request);

    /**
     * 撤销数据授权。
     *
     * @param id 授权编号
     * @param operator 操作人
     */
    void revoke(Long id, String operator);

    /**
     * 批量撤销数据授权。
     *
     * @param ids 授权编号列表
     * @param operator 操作人
     */
    void revokeBatch(List<Long> ids, String operator);

    /**
     * 批量删除数据授权，删除前自动撤权，整批操作在同一事务内完成。
     *
     * @param ids 授权编号列表
     * @param operator 操作人
     */
    void deleteBatch(List<Long> ids, String operator);

    /**
     * 查询数据授权分页列表。
     *
     * @param request 分页及筛选条件
     * @return 数据授权分页结果
     */
    PageResult<DataAuthorizationRespVO> page(DataAuthorizationPageReqVO request);

    /**
     * 查询数据授权详情。
     *
     * @param id 授权编号
     * @return 数据授权详情
     */
    DataAuthorizationRespVO getDetail(Long id);

    /**
     * 查询授权记录列表。
     *
     * @return 授权记录列表
     */
    List<AuthGrantDO> list();

    /**
     * 根据编号查询授权记录。
     *
     * @param id 授权编号
     * @return 授权记录
     */
    AuthGrantDO get(Long id);

    /**
     * 查询数据授权的字段权限。
     *
     * @param grantId 授权编号
     * @return 字段权限列表
     */
    List<AuthGrantFieldDO> getFields(Long grantId);
}
