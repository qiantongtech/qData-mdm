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

package tech.qiantong.qdata.mdm.model.service.encoding;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingVersionPageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingVersionSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.encoding.ModelEncodingVersionDO;

import java.util.Collection;

/**
 * 编码方案版本Service接口
 *
 * @author qdata
 * @date 2026-09-17
 */
public interface IModelEncodingVersionService extends IService<ModelEncodingVersionDO> {

    /**
     * 获得编码方案版本分页列表
     *
     * @param pageReqVO 分页请求
     * @return 编码方案版本分页列表
     */
    PageResult<ModelEncodingVersionDO> getModelEncodingVersionPage(ModelEncodingVersionPageReqVO pageReqVO);

    /**
     * 创建编码方案版本
     *
     * @param createReqVO 编码方案版本信息
     * @return 编码方案版本编号
     */
    Long createModelEncodingVersion(ModelEncodingVersionSaveReqVO createReqVO);

    /**
     * 更新编码方案版本
     *
     * @param updateReqVO 编码方案版本信息
     */
    int updateModelEncodingVersion(ModelEncodingVersionSaveReqVO updateReqVO);

    /**
     * 更新编码方案版本状态
     *
     * @param id 编码方案版本编号
     * @param status 版本状态
     * @return 更新结果
     */
    int updateModelEncodingVersionStatus(Long id, Integer status);

    /**
     * 删除编码方案版本
     *
     * @param idList 编码方案版本编号
     */
    int removeModelEncodingVersion(Collection<Long> idList);

    /**
     * 获得编码方案版本详情
     *
     * @param id 编码方案版本编号
     * @return 编码方案版本
     */
    ModelEncodingVersionDO getModelEncodingVersionById(Long id);

}
