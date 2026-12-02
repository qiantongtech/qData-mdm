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

package tech.qiantong.qdata.mdm.system.dal.mapper.monitor;

import tech.qiantong.qdata.mdm.system.dal.dataobject.monitor.ContainerServerDO;
import java.util.Arrays;

import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.mdm.system.controller.admin.monitor.vo.ContainerServerPageReqVO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mdm.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 容器管理-服务器配置Mapper接口
 *
 * @author CHAOS
 * @date 2025-09-02
 */
public interface ContainerServerMapper extends BaseMapperX<ContainerServerDO> {

    default PageResult<ContainerServerDO> selectPage(ContainerServerPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<ContainerServerDO>()
                .eqIfPresent(ContainerServerDO::getId, reqVO.getId())
                .likeIfPresent(ContainerServerDO::getServerName, reqVO.getServerName())
                .eqIfPresent(ContainerServerDO::getSshHost, reqVO.getSshHost())
                .eqIfPresent(ContainerServerDO::getSshPort, reqVO.getSshPort())
                .likeIfPresent(ContainerServerDO::getUserName, reqVO.getUserName())
                .eqIfPresent(ContainerServerDO::getServerStatus, reqVO.getServerStatus())
                .eqIfPresent(ContainerServerDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(ContainerServerDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
