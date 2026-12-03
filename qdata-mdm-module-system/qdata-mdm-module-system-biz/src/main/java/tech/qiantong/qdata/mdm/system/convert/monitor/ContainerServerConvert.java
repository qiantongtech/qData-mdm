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

package tech.qiantong.qdata.mdm.system.convert.monitor;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.system.controller.admin.monitor.vo.ContainerServerPageReqVO;
import tech.qiantong.qdata.mdm.system.controller.admin.monitor.vo.ContainerServerRespVO;
import tech.qiantong.qdata.mdm.system.controller.admin.monitor.vo.ContainerServerSaveReqVO;
import tech.qiantong.qdata.mdm.system.dal.dataobject.monitor.ContainerServerDO;

/**
 * 容器管理-服务器配置 Convert
 *
 * @author CHAOS
 * @date 2025-09-02
 */
@Mapper
public interface ContainerServerConvert {
    ContainerServerConvert INSTANCE = Mappers.getMapper(ContainerServerConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param containerServerPageReqVO 请求参数
     * @return ContainerServerDO
     */
     ContainerServerDO convertToDO(ContainerServerPageReqVO containerServerPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param containerServerSaveReqVO 保存请求参数
     * @return ContainerServerDO
     */
     ContainerServerDO convertToDO(ContainerServerSaveReqVO containerServerSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param containerServerDO 实体对象
     * @return ContainerServerRespVO
     */
     ContainerServerRespVO convertToRespVO(ContainerServerDO containerServerDO);

    /**
     * DOList 转换为 RespVOList
     * @param containerServerDOList 实体对象列表
     * @return List<ContainerServerRespVO>
     */
     List<ContainerServerRespVO> convertToRespVOList(List<ContainerServerDO> containerServerDOList);
}
