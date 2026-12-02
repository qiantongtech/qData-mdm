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

package tech.qiantong.qdata.mdm.rule.convert.ruleSurvivor;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleSurvivor.vo.RuleSurvivorPageReqVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleSurvivor.vo.RuleSurvivorRespVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleSurvivor.vo.RuleSurvivorSaveReqVO;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleSurvivor.RuleSurvivorDO;

/**
 * 生存规则 Convert
 *
 * @author qdata
 * @date 2026-09-17
 */
@Mapper
public interface RuleSurvivorConvert {
    RuleSurvivorConvert INSTANCE = Mappers.getMapper(RuleSurvivorConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param ruleSurvivorPageReqVO 请求参数
     * @return RuleSurvivorDO
     */
     RuleSurvivorDO convertToDO(RuleSurvivorPageReqVO ruleSurvivorPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param ruleSurvivorSaveReqVO 保存请求参数
     * @return RuleSurvivorDO
     */
     RuleSurvivorDO convertToDO(RuleSurvivorSaveReqVO ruleSurvivorSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param ruleSurvivorDO 实体对象
     * @return RuleSurvivorRespVO
     */
     RuleSurvivorRespVO convertToRespVO(RuleSurvivorDO ruleSurvivorDO);

    /**
     * DOList 转换为 RespVOList
     * @param ruleSurvivorDOList 实体对象列表
     * @return List<RuleSurvivorRespVO>
     */
     List<RuleSurvivorRespVO> convertToRespVOList(List<RuleSurvivorDO> ruleSurvivorDOList);
}
