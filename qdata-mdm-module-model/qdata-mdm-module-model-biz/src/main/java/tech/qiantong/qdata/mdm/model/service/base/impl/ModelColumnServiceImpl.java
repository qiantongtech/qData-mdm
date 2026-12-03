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

package tech.qiantong.qdata.mdm.model.service.base.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelColumnPageReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelColumnDO;
import tech.qiantong.qdata.mdm.model.dal.mapper.base.ModelColumnMapper;
import tech.qiantong.qdata.mdm.model.service.base.IModelColumnService;

import javax.annotation.Resource;
import java.util.List;

/**
 * 主数据模型字段定义Service业务层处理
 *
 * @author qdata
 * @date 2026-09-20
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ModelColumnServiceImpl extends ServiceImpl<ModelColumnMapper, ModelColumnDO> implements IModelColumnService {
    @Resource
    private ModelColumnMapper modelColumnMapper;

    @Override
    public boolean checkCodeUnique(String code, Long id) {
        QueryWrapper<ModelColumnDO> wrapper = new QueryWrapper<>();
        wrapper.eq("code", code);
        if (id != null) wrapper.ne("id", id);
        return modelColumnMapper.selectCount(wrapper) == 0;
    }

    @Override
    public ModelColumnDO getModelColumnById(Long id) {
        return modelColumnMapper.selectById(id);
    }

    @Override
    public List<ModelColumnDO> getModelColumnListByReqVO(ModelColumnPageReqVO pageReqVO) {
        MPJLambdaWrapper<ModelColumnDO> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq("model_id", pageReqVO.getModelId());
        return modelColumnMapper.selectList(wrapper);
    }

    @Override
    public List<ModelColumnDO> getModelColumnList() {
        return modelColumnMapper.selectList();
    }
}
