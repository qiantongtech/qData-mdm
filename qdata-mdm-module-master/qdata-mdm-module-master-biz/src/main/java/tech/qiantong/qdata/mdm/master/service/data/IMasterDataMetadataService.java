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

package tech.qiantong.qdata.mdm.master.service.data;

import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterDataMetadataRespVO;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterMaintenanceFormConfigRespVO;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterColumnRespVO;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterModelRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedRespDTO;

import java.util.List;

/** 主数据列表和详情的模型、字段定义读取入口。 */
public interface IMasterDataMetadataService {
    /** 只读取成功发布标识和基本信息，不加载字段、物化绑定或业务数据。 */
    ModelPublishedRespDTO getPublishedModel(Long instanceId, Long modelId);

    MasterDataMetadataRespVO getMetadata(Long instanceId);
    MasterDataMetadataRespVO getMetadata(Long instanceId, Long modelId);
    MasterMaintenanceFormConfigRespVO getMaintenanceFormConfig(Long instanceId, Long modelId, Long modelVersionId);
    MasterModelRespDTO getModel(Long instanceId);
    MasterModelRespDTO getModel(Long instanceId, Long modelId);
    /** 一次读取主模型发布定义，按需绑定权威主表；instanceId为空时读取当前成功实例。 */
    MasterModelRespDTO getPublishedDefinition(Long instanceId, Long modelId, boolean includeAuthorityTable);
    /** 按同一份模型元数据生成字段定义，供列表和详情共同使用。 */
    List<MasterColumnRespVO> getColumns(MasterModelRespDTO model);
}
