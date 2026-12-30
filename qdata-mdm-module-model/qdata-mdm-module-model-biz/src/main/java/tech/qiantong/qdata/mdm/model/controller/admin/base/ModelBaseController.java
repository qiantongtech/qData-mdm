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

package tech.qiantong.qdata.mdm.model.controller.admin.base;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.mdm.common.annotation.Log;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.enums.BusinessType;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.*;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelBaseDO;
import tech.qiantong.qdata.mdm.model.service.base.IModelBaseService;
import tech.qiantong.qdata.mdm.model.approval.ModelApprovalService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 主数据模型基本信息Controller
 *
 * @author qdata
 * @date 2026-09-18
 */
@Tag(name = "主数据模型基本信息")
@RestController
@RequestMapping("/model/base")
@Validated
public class ModelBaseController extends BaseController {
    @Resource
    private IModelBaseService modelBaseService;

    @Resource
    private ModelApprovalService approvals;

    /**
     * 查询模型的历次送审摘要。列表权限不等于读取流程快照的权限。
     */
    @Operation(summary = "查询当前模型的审批记录")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping("/{id}/approval-records")
    public CommonResult<List<ModelApprovalRecordRespVO>> approvalRecords(@PathVariable Long id) {
        return CommonResult.success(approvals.records(id));
    }

    /**
     * 按流程实例读取模型审批快照。只读查看和待办办理分别校验，不能仅凭模型 ID 获取详情。
     */
    @Operation(summary = "按流程任务权限查询模型审批快照")
    @GetMapping("/{id}/approval")
    public CommonResult<JSONObject> approvalDetail(@PathVariable Long id, @RequestParam String processInstanceId,
                                                   @RequestParam(required = false) String taskId,
                                                   @RequestParam(defaultValue = "false") boolean readOnly) {
        return CommonResult.success(approvals.detail(id, processInstanceId, taskId, readOnly));
    }

    @Operation(summary = "查询主数据模型基本信息列表")
    @PreAuthorize("@ss.hasPermi('model:base:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<ModelBaseRespVO>> list(ModelBasePageReqVO modelBase) {
        PageResult<ModelBaseDO> page = modelBaseService.getModelBasePage(modelBase);
        return CommonResult.success(BeanUtils.toBean(page, ModelBaseRespVO.class));
    }

    @Operation(summary = "查询主数据域下的关联模型")
    @PreAuthorize("@ss.hasPermi('model:base:list')")
    @GetMapping("/related")
    public CommonResult<List<ModelBaseRespVO>> related(ModelBasePageReqVO reqVO) {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        reqVO.setIncludeDescendantLayers(reqVO.getLayerId() != null);
        PageResult<ModelBaseDO> page = modelBaseService.getModelBasePage(reqVO);
        return CommonResult.success(BeanUtils.toBean(page.getRows(), ModelBaseRespVO.class));
    }

    @Operation(summary = "获取主数据模型基本信息详细信息")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<ModelBaseRespVO> getInfo(@PathVariable("id") Long id) {
        ModelBaseDO modelBaseDO = modelBaseService.getModelBaseById(id);
        return CommonResult.success(BeanUtils.toBean(modelBaseDO, ModelBaseRespVO.class));
    }

    /**
     * 查询模型关系图谱。查询参数包含 ID 时从指定模型开始查询；未传 ID 时按其他条件选择起始模型。
     */
    @Operation(summary = "查询模型关系图谱")
    @PreAuthorize("@ss.hasPermi('model:base:query')")
    @GetMapping("/graph")
    public CommonResult<ModelRelationGraphRespVO> graph(ModelRelationGraphReqVO reqVO) {
        return CommonResult.success(modelBaseService.getModelRelationGraph(reqVO));
    }

    @Operation(summary = "新增主数据模型基本信息")
    @PreAuthorize("@ss.hasPermi('model:base:add')")
    @Log(title = "主数据模型基本信息", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody ModelBaseSaveReqVO modelBase) {
        modelBase.setCreatorId(getUserId());
        modelBase.setCreateBy(getNickName());
        modelBase.setCreateTime(DateUtil.date());
        return CommonResult.success(modelBaseService.createModelBase(modelBase));
    }

    @Operation(summary = "修改主数据模型基本信息")
    @PreAuthorize("@ss.hasPermi('model:base:edit')")
    @Log(title = "主数据模型基本信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody ModelBaseSaveReqVO modelBase) {
        modelBase.setUpdatorId(getUserId());
        modelBase.setUpdateBy(getNickName());
        modelBase.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(modelBaseService.updateModelBase(modelBase));
    }

    /**
     * 提交发布审批，返回在审版本及流程实例 ID。物化由审批通过回调执行。
     */
    @Operation(summary = "提交主数据模型发布审批")
    @PreAuthorize("@ss.hasPermi('model:base:edit')")
    @Log(title = "主数据模型", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/publish")
    public CommonResult<ModelBasePublishRespVO> publish(@PathVariable Long id,
                                                        @Valid @RequestBody ModelBasePublishReqVO publishReqVO) {
        return CommonResult.success(modelBaseService.publishModelBase(id, publishReqVO, getUserId(), getNickName()));
    }

    /**
     * 登记停用申请，提交成功时模型仍保留已发布状态。
     */
    @Operation(summary = "提交模型停用审批")
    @PreAuthorize("@ss.hasPermi('model:base:edit')")
    @Log(title = "主数据模型", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/disable")
    public CommonResult<Integer> disable(@PathVariable Long id) {
        return CommonResult.toAjax(modelBaseService.disableModelBase(id, getUserId(), getNickName()));
    }

    /**
     * 批量提交发布审批；返回各模型的送审结果，不代表已发布成功。
     */
    @Operation(summary = "批量发布主数据模型")
    @PreAuthorize("@ss.hasPermi('model:base:edit')")
    @Log(title = "批量发布主数据模型", businessType = BusinessType.UPDATE)
    @PostMapping("/batch/publish")
    public CommonResult<ModelBaseBatchRespVO> batchPublish(@Valid @RequestBody ModelBaseBatchPublishReqVO request) {
        return CommonResult.success(modelBaseService.batchPublishModelBase(request, getUserId(), getNickName()));
    }

    @Operation(summary = "批量停用主数据模型")
    @PreAuthorize("@ss.hasPermi('model:base:edit')")
    @Log(title = "批量停用主数据模型", businessType = BusinessType.UPDATE)
    @PostMapping("/batch/disable")
    public CommonResult<ModelBaseBatchRespVO> batchDisable(@Valid @RequestBody ModelBaseBatchReqVO request) {
        return CommonResult.success(modelBaseService.batchDisableModelBase(request, getUserId(), getNickName()));
    }

    @Operation(summary = "批量删除主数据模型草稿")
    @PreAuthorize("@ss.hasPermi('model:base:remove')")
    @Log(title = "批量删除主数据模型草稿", businessType = BusinessType.DELETE)
    @DeleteMapping("/batch")
    public CommonResult<ModelBaseBatchRespVO> batchDelete(@Valid @RequestBody ModelBaseBatchReqVO request) {
        return CommonResult.success(modelBaseService.batchRemoveModelBase(request));
    }

    @Operation(summary = "删除主数据模型基本信息")
    @PreAuthorize("@ss.hasPermi('model:base:remove')")
    @Log(title = "主数据模型基本信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(modelBaseService.removeModelBase(Arrays.asList(ids)));
    }

}
