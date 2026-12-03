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
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingItemPageReqVO;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingItemRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.encoding.vo.ModelEncodingItemSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.encoding.ModelEncodingItemDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 编码方案规则段Service接口
 *
 * @author qdata
 * @date 2026-09-17
 */
public interface IModelEncodingItemService extends IService<ModelEncodingItemDO> {

    /**
     * 获得编码方案规则段分页列表
     *
     * @param pageReqVO 分页请求
     * @return 编码方案规则段分页列表
     */
    PageResult<ModelEncodingItemDO> getModelEncodingItemPage(ModelEncodingItemPageReqVO pageReqVO);

    /**
     * 创建编码方案规则段
     *
     * @param createReqVO 编码方案规则段信息
     * @return 编码方案规则段编号
     */
    Long createModelEncodingItem(ModelEncodingItemSaveReqVO createReqVO);

    /**
     * 更新编码方案规则段
     *
     * @param updateReqVO 编码方案规则段信息
     */
    int updateModelEncodingItem(ModelEncodingItemSaveReqVO updateReqVO);

    /**
     * 按编码版本事务性保存整套规则段。
     *
     * @param encodingVersionId 编码版本ID
     * @param items 按生成顺序排列的规则段
     */
    void saveModelEncodingItems(Long encodingVersionId, List<ModelEncodingItemSaveReqVO> items);

    /**
     * 删除编码方案规则段
     *
     * @param idList 编码方案规则段编号
     */
    int removeModelEncodingItem(Collection<Long> idList);

    /**
     * 获得编码方案规则段详情
     *
     * @param id 编码方案规则段编号
     * @return 编码方案规则段
     */
    ModelEncodingItemDO getModelEncodingItemById(Long id);

}
