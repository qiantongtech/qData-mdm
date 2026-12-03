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

package tech.qiantong.qdata.mdm.rule.service.ruleQuality;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleQuality.QualityMergePendingDO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleQuality.vo.RuleQualityRespVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleQuality.vo.RuleQualitySaveReqVO;
import tech.qiantong.qdata.mdm.rule.controller.admin.ruleQuality.vo.RuleQualityPageReqVO;
import tech.qiantong.qdata.mdm.rule.dal.dataobject.ruleQuality.RuleQualityDO;
/**
 * 质量规则Service接口
 *
 * @author qdata
 * @date 2026-09-18
 */
public interface IRuleQualityService extends IService<RuleQualityDO> {

    /**
     * 获得质量规则分页列表
     *
     * @param pageReqVO 分页请求
     * @return 质量规则分页列表
     */
    PageResult<RuleQualityDO> getRuleQualityPage(RuleQualityPageReqVO pageReqVO);

    PageResult<QualityMergePendingDO> getMergeRecords(Long ruleId, PageParam page);

    /**
     * 创建质量规则
     *
     * @param createReqVO 质量规则信息
     * @return 质量规则编号
     */
    Long createRuleQuality(RuleQualitySaveReqVO createReqVO);

    /**
     * 更新质量规则
     *
     * @param updateReqVO 质量规则信息
     */
    int updateRuleQuality(RuleQualitySaveReqVO updateReqVO);

    /**
     * 删除质量规则
     *
     * @param idList 质量规则编号
     */
    int removeRuleQuality(Collection<Long> idList);

    /**
     * 获得质量规则详情
     *
     * @param id 质量规则编号
     * @return 质量规则
     */
    RuleQualityDO getRuleQualityById(Long id);

    /**
     * 获得全部质量规则列表
     *
     * @return 质量规则列表
     */
    List<RuleQualityDO> getRuleQualityList();

    /**
     * 获得全部质量规则 Map
     *
     * @return 质量规则 Map
     */
    Map<Long, RuleQualityDO> getRuleQualityMap();


    /**
     * 导入质量规则数据
     *
     * @param importExcelList 质量规则数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importRuleQuality(List<RuleQualityRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
