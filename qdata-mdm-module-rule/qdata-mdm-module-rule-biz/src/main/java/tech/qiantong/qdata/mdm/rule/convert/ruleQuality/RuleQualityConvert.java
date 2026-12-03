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

package tech.qiantong.qdata.mdm.rule.convert.ruleQuality;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleQuality.vo.RuleQualityPageReqVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleQuality.vo.RuleQualityRespVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleQuality.vo.RuleQualitySaveReqVO;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleQuality.RuleQualityDO;

/**
 * 质量规则 Convert
 *
 * @author qdata
 * @date 2026-09-18
 */
@Mapper
public interface RuleQualityConvert {
    RuleQualityConvert INSTANCE = Mappers.getMapper(RuleQualityConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param ruleQualityPageReqVO 请求参数
     * @return RuleQualityDO
     */
     RuleQualityDO convertToDO(RuleQualityPageReqVO ruleQualityPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param ruleQualitySaveReqVO 保存请求参数
     * @return RuleQualityDO
     */
     RuleQualityDO convertToDO(RuleQualitySaveReqVO ruleQualitySaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param ruleQualityDO 实体对象
     * @return RuleQualityRespVO
     */
     RuleQualityRespVO convertToRespVO(RuleQualityDO ruleQualityDO);

    /**
     * DOList 转换为 RespVOList
     * @param ruleQualityDOList 实体对象列表
     * @return List<RuleQualityRespVO>
     */
     List<RuleQualityRespVO> convertToRespVOList(List<RuleQualityDO> ruleQualityDOList);
}
