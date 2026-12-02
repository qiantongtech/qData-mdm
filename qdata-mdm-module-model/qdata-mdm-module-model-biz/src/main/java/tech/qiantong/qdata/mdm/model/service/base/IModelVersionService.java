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

package tech.qiantong.qdata.mdm.model.service.base;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelVersionPageReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelVersionDO;

/**
 * 主数据模型版本Service接口
 *
 * @author qdata
 * @date 2026-09-18
 */
public interface IModelVersionService extends IService<ModelVersionDO> {


    /**
     * 获得主数据模型版本分页列表
     *
     * @param pageReqVO 分页请求
     * @return 主数据模型版本分页列表
     */
    PageResult<ModelVersionDO> getModelVersionPage(ModelVersionPageReqVO pageReqVO);

    /**
     * 获得主数据模型版本详情
     *
     * @param id 主数据模型版本编号
     * @return 主数据模型版本
     */
    ModelVersionDO getModelVersionById(Long id);
}
