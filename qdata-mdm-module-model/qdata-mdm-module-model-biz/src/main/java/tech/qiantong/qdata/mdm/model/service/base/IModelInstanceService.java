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
import tech.qiantong.qdata.mdm.model.base.dto.ModelInstanceHistoryRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelInstanceReqDTO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelInstanceDO;

import java.util.List;

/**
 * 模型发布实例Service接口
 *
 * @author qdata
 * @date 2026-09-24
 */
public interface IModelInstanceService extends IService<ModelInstanceDO> {
    /**
     * 查询指定主模型的全部发布实例，供详情页展示和前端分页。
     */
    List<ModelInstanceHistoryRespDTO> getModelInstanceHistory(Long modelId);

    /**
     * 获得模型发布实例列表
     *
     * @return 模型发布实例列表
     */
    List<ModelInstanceDO> getModelInstanceList(ModelInstanceReqDTO reqDTO);
}
