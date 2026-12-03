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

package tech.qiantong.qdata.mdm.dist.service.target;

import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.dist.controller.admin.target.vo.DistTargetSystemSaveReqVO;
import tech.qiantong.qdata.mdm.dist.controller.admin.target.vo.DistTargetSystemPageReqVO;
import tech.qiantong.qdata.mdm.dist.controller.admin.target.vo.DistTargetSystemRespVO;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.target.DistTargetSystemDO;
/**
 * 分发目标系统Service接口
 *
 * @author zhangyanyan
 * @date 2026-10-10
 */
public interface IDistTargetSystemService extends IService<DistTargetSystemDO> {

    /**
     * 获得分发目标系统分页列表
     *
     * @param pageReqVO 分页请求
     * @return 分发目标系统分页列表
     */
    PageResult<DistTargetSystemDO> getDistTargetSystemPage(DistTargetSystemPageReqVO pageReqVO);

    /**
     * 查询目标系统分页数据，并补齐创建人、负责人和关联任务数。
     *
     * @param pageReqVO 查询和分页条件
     * @return 包含页面展示信息的目标系统分页数据
     */
    PageResult<DistTargetSystemRespVO> getDistTargetSystemPageDetail(DistTargetSystemPageReqVO pageReqVO);

    /**
     * 查询目标系统详情，并补齐创建人和负责人的最新资料。
     *
     * @param id 目标系统 ID
     * @return 目标系统详情；不存在时返回 null
     */
    DistTargetSystemRespVO getDistTargetSystemDetail(Long id);

    /**
     * 创建分发目标系统
     *
     * @param createReqVO 分发目标系统信息
     * @return 分发目标系统编号
     */
    Long createDistTargetSystem(DistTargetSystemSaveReqVO createReqVO);

    /**
     * 更新分发目标系统
     *
     * @param updateReqVO 分发目标系统信息
     * @return 受影响的记录数
     */
    int updateDistTargetSystem(DistTargetSystemSaveReqVO updateReqVO);

    /**
     * 删除分发目标系统
     *
     * @param idList 分发目标系统编号
     * @return 受影响的记录数
     */
    int removeDistTargetSystem(Collection<Long> idList);

    /**
     * 获得分发目标系统详情
     *
     * @param id 分发目标系统编号
     * @return 分发目标系统
     */
    DistTargetSystemDO getDistTargetSystemById(Long id);


}
