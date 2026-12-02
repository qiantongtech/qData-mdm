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

package tech.qiantong.qdata.mdm.dist.service.task.impl;

import javax.annotation.Resource;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.dist.controller.admin.task.vo.DistTaskInstanceLogPageReqVO;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.task.DistTaskInstanceLogDO;
import tech.qiantong.qdata.mdm.dist.dal.mapper.task.DistTaskInstanceLogMapper;
import tech.qiantong.qdata.mdm.dist.service.task.IDistTaskInstanceLogService;
/**
 * 分发任务执行日志Service业务层处理
 *
 * @author qdata
 * @date 2026-10-13
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class DistTaskInstanceLogServiceImpl  extends ServiceImpl<DistTaskInstanceLogMapper,DistTaskInstanceLogDO> implements IDistTaskInstanceLogService {
    @Resource
    private DistTaskInstanceLogMapper distTaskInstanceLogMapper;

    @Override
    public PageResult<DistTaskInstanceLogDO> getDistTaskInstanceLogPage(DistTaskInstanceLogPageReqVO pageReqVO) {
        return distTaskInstanceLogMapper.selectPage(pageReqVO);
    }

}
