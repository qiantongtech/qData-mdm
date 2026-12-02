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

package tech.qiantong.qdata.mdm.rule.convert.ruleMatch;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleMatch.vo.RuleMatchPageReqVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleMatch.vo.RuleMatchRespVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleMatch.vo.RuleMatchSaveReqVO;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleMatch.RuleMatchDO;

/**
 * 匹配规则 Convert
 *
 * @author qdata
 * @date 2026-09-15
 */
@Mapper
public interface RuleMatchConvert {
    RuleMatchConvert INSTANCE = Mappers.getMapper(RuleMatchConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param ruleMatchPageReqVO 请求参数
     * @return RuleMatchDO
     */
     RuleMatchDO convertToDO(RuleMatchPageReqVO ruleMatchPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param ruleMatchSaveReqVO 保存请求参数
     * @return RuleMatchDO
     */
     RuleMatchDO convertToDO(RuleMatchSaveReqVO ruleMatchSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param ruleMatchDO 实体对象
     * @return RuleMatchRespVO
     */
     RuleMatchRespVO convertToRespVO(RuleMatchDO ruleMatchDO);

    /**
     * DOList 转换为 RespVOList
     * @param ruleMatchDOList 实体对象列表
     * @return List<RuleMatchRespVO>
     */
     List<RuleMatchRespVO> convertToRespVOList(List<RuleMatchDO> ruleMatchDOList);
}
