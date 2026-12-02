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

package tech.qiantong.qdata.mdm.master.dal.mapper.change;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.MasterChangePageReqVO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeDO;
import tech.qiantong.qdata.mdm.master.dal.dto.change.MasterChangeRecordDTO;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;

/**
 * MASTER_CHANGE 权威主数据变更记录 Mapper。
 */
public interface MasterChangeMapper extends BaseMapperX<MasterChangeDO> {

    /**
     * 分页查询指定主数据记录已生效的业务变更，并关联有效申请单号。
     *
     * @param page 分页参数
     * @param modelId 主数据模型 ID
     * @param masterRecordId 权威主数据记录 ID
     * @param reqVO 分页及排序参数，XML 仅开放 id，其他字段采用默认排序
     * @return 变更分页以及列表展示所需字段
     */
    IPage<MasterChangeRecordDTO> selectEffectiveChangePage(
            Page<MasterChangeRecordDTO> page,
            @Param("modelId") Long modelId,
            @Param("masterRecordId") Long masterRecordId,
            @Param("req") MasterChangePageReqVO reqVO);
}
