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

package tech.qiantong.qdata.mdm.merge.service.detect;

import tech.qiantong.qdata.mdm.merge.controller.admin.detect.vo.MergeDetectScopeRespVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.detect.vo.MergeDetectStartReqVO;
import tech.qiantong.qdata.mdm.merge.controller.admin.detect.vo.MergeTaskRespVO;
import tech.qiantong.qdata.mdm.merge.domain.detect.MergeDetectContextBO;
import tech.qiantong.qdata.mdm.merge.domain.source.MergeSourceRecordBO;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceDO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelBaseDO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 重复检测的数据范围与快照查询。
 *
 * @author chentangwen
 */
public interface IMergeDetectScopeService {

    /** 固定本次检测上下文；无有效模型、规则或待治理目标时抛出业务异常。 */
    MergeDetectContextBO prepareDetection(MergeDetectStartReqVO request);

    /** 查询范围预览；不创建运行实例或改变来源治理状态。 */
    MergeDetectScopeRespVO previewScope(MergeDetectStartReqVO request);

    /** 补充列表统计；同一页内复用同模型的数据查询。 */
    void fillTaskMetrics(List<MergeTaskRespVO> rows);

    /** 查询已发布的有效模型；未发布时抛出业务异常。 */
    ModelBaseDO requirePublishedModel(Long modelId);

    /** 批量查询来源系统信息。 */
    Map<Long, IngestSourceDO> loadSystems(List<MergeSourceRecordBO> sources);

    /** 查询当前模型内仍被有效候选组占用的来源记录编号。 */
    Set<Long> occupiedSourceIds(Long modelId, List<Long> sourceIds);
}
