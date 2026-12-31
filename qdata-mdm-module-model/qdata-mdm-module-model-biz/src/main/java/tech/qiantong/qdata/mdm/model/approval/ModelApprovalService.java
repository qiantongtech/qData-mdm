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

package tech.qiantong.qdata.mdm.model.approval;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.StringUtils;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalApi;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalSubmitReqDTO;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelApprovalRecordRespVO;
import tech.qiantong.qdata.mdm.model.controller.admin.base.vo.ModelBaseSaveReqVO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelApprovalDO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelBaseDO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelInstanceDO;
import tech.qiantong.qdata.mdm.model.dal.mapper.base.ModelApprovalMapper;
import tech.qiantong.qdata.mdm.model.dal.mapper.base.ModelInstanceMapper;
import tech.qiantong.qdata.mdm.model.enums.materialization.ModelPublishStatus;

import javax.annotation.Resource;
import java.util.*;

/**
 * 提交和结束登记都加入模型操作的事务。正式版本状态始终由原模型生命周期维护。
 */
@Service
public class ModelApprovalService {
    @Resource
    private ModelApprovalMapper mapper;
    @Resource
    private ModelInstanceMapper instanceMapper;
    @Resource
    private ApprovalApi approvalApi;

    /**
     * 按提交时间返回模型审批摘要。申请编号使用流程实例 ID，仅对审批中的实例批量查询当前节点。
     */
    public List<ModelApprovalRecordRespVO> records(Long modelId) {
        List<ModelApprovalRecordRespVO> rows = mapper.selectRecords(modelId);
        if (rows.isEmpty()) return rows;
        List<String> running = new ArrayList<>();
        for (ModelApprovalRecordRespVO row : rows) {
            if (ApprovalStatusEnum.RUNNING.name().equals(row.getApprovalStatus())) {
                running.add(row.getProcessInstanceId());
            }
        }
        Map<String, String> nodes = approvalApi.getCurrentNodeNames(running);
        for (ModelApprovalRecordRespVO row : rows) {
            String id = row.getProcessInstanceId();
            row.setRequestNo(id);
            row.setCurrentNode(nodes.get(id));
        }
        return rows;
    }

    /**
     * 锁定主模型行后检查三类在途审批，避免保存、删除或另一次送审与现有申请冲突。
     * 调用方需在同一事务内完成后续写入。
     */
    public void lockForChange(Long modelId) {
        if (modelId == null || mapper.lockModel(modelId) == null) {
            throw new ServiceException("主模型不存在或已删除", HttpStatus.WARN);
        }
        if (mapper.countRunning(modelId) > 0) {
            throw new ServiceException("模型审批中，请等待审批结束", HttpStatus.WARN);
        }
    }

    /**
     * 登记已发布模型的修改申请。审批页只展示前后差异，回调执行时读取单独保存的完整请求。
     *
     * @param model 已锁定的主模型及其当前发布版本
     * @param request 审批通过后创建修订版所需的完整修改请求
     * @param before 修改前的模型、子模型和字段差异快照
     * @param after 修改后的差异快照，包含新增和删除标记
     */
    public void submitUpdate(ModelBaseDO model, ModelBaseSaveReqVO request,
                             Map<String, Object> before, Map<String, Object> after) {
        submit(model, ModelApprovalType.UPDATE, request.getUpdatorId(), request.getUpdateBy(),
                null, JSON.toJSONString(request), JSONObject.of("before", before, "after", after));
    }

    /**
     * 校验发布目标并冻结主子模型的字段配置。已有成功发布实例时，必须沿用该实例的数据源。
     *
     * @return 本次审批的流程实例 ID，不是物化实例 ID
     */
    public String submitPublish(ModelBaseDO model, Long datasourceId, Long userId, String userName) {
        String datasourceName = datasourceId == null ? null : mapper.selectDatasourceName(datasourceId);
        if (StringUtils.isBlank(datasourceName)) {
            throw new ServiceException("目标数据连接不存在或已停用", HttpStatus.WARN);
        }
        String datasourceType = mapper.selectDatasourceType(datasourceId);
        // 再次发布要沿用上次成功物化的数据源，不能根据最近一次发布尝试来确定目标库。
        if (model.getPublishedInstanceId() != null) {
            ModelInstanceDO base = instanceMapper.selectById(model.getPublishedInstanceId());
            if (base == null || !model.getId().equals(base.getModelId())
                    || !ModelPublishStatus.SUCCEEDED.name().equals(base.getStatus())
                    || !datasourceId.equals(base.getDatasourceId())) {
                throw new ServiceException("已发布模型必须使用原成功发布的数据连接", HttpStatus.WARN);
            }
        }
        List<JSONObject> tables = new ArrayList<>();
        tables.add(table(model));
        for (ModelBaseDO child : Optional.ofNullable(model.getSubModels()).orElse(Collections.emptyList())) {
            tables.add(table(child));
        }
        JSONObject detail = JSONObject.of("datasourceName", datasourceName, "tables", tables);
        if (StringUtils.isNotBlank(datasourceType)) {
            detail.put("datasourceType", datasourceType);
        }
        return submit(model, ModelApprovalType.PUBLISH, userId, userName, datasourceId, null, detail);
    }

    /**
     * 提取发布页使用的单张表快照，保留原始字段类别和子模型说明。
     */
    private JSONObject table(ModelBaseDO model) {
        return JSONObject.of("name", model.getName(), "code", model.getCode(),
                "description", model.getDescription(), "fields", model.getFields());
    }

    /**
     * 只登记停用申请；审批通过前不改变正式版本的可用性。
     */
    public void submitDisable(ModelBaseDO model, Long userId, String userName) {
        submit(model, ModelApprovalType.DISABLE, userId, userName, null, null, new JSONObject());
    }

    /**
     * 发起工作流并以返回的实例 ID 登记模型申请。工作流表单只传递审批摘要，业务快照单独保存。
     *
     * @param model 送审的主模型及其实际版本
     * @param type 要绑定的模型审批业务类型
     * @param userId 申请人的用户 ID
     * @param userName 提交时记录的申请人姓名
     * @param datasourceId 发布操作的目标数据源，其他操作为空
     * @param requestData 修改审批通过后要执行的完整保存请求，其他操作为空
     * @param detail 操作专属的展示快照，本方法会补入模型和版本信息
     * @return 流程实例 ID，用于关联审批历史和终态回调
     */
    private String submit(ModelBaseDO model, ModelApprovalType type, Long userId, String userName,
                          Long datasourceId, String requestData, JSONObject detail) {
        JSONObject form = JSONObject.of("modelId", model.getId().toString(), "modelCode", model.getCode(),
                "modelName", model.getName(), "versionNo", model.getVersion().getVersionNo(),
                "operation", type.getBizName());
        if (datasourceId != null) {
            form.put("datasourceId", datasourceId.toString());
            form.put("datasourceName", detail.getString("datasourceName"));
        }
        // 工作流只接收表单摘要；审批页还要保留送审时的版本状态，不能到查看时再查当前版本。
        detail.putAll(form);
        detail.put("description", model.getDescription());
        detail.put("versionStatus", model.getVersion().getStatus());
        ApprovalRespDTO result = approvalApi.submit(ApprovalSubmitReqDTO.builder()
                .bizType(type.getBizType()).bizId(model.getId().toString())
                .starterUserId(userId).starterName(userName).formData(form).build());
        if (result == null || StringUtils.isBlank(result.getProcessInstanceId())) {
            throw new ServiceException("审批流程未返回实例编号");
        }
        // 同一模型可以多次送审，用本次流程实例 ID 关联快照和回调，不能只按模型 ID 查找。
        ModelApprovalDO application = new ModelApprovalDO();
        application.setProcessInstanceId(result.getProcessInstanceId());
        application.setModelId(model.getId());
        application.setVersionId(model.getVersionId());
        application.setVersionStatus(model.getVersion().getStatus());
        application.setBizType(type.getBizType());
        application.setStatus(ApprovalStatusEnum.RUNNING.name());
        application.setDatasourceId(datasourceId);
        application.setCreatorId(userId);
        application.setCreateBy(userName);
        // 修改回调需要完整保存参数；详情接口仅读取展示快照，不返回这份请求。
        application.setRequestData(requestData);
        application.setDetailData(JSON.toJSONString(detail));
        if (mapper.insert(application) != 1) throw new ServiceException("模型审批登记失败");
        return result.getProcessInstanceId();
    }

    /**
     * 按模型和流程实例读取提交快照，不依赖当前模型是否仍存在。
     * 只读入口校验查看权限，办理入口校验当前任务的办理权限。
     */
    public JSONObject detail(Long modelId, String instanceId, String taskId, boolean readOnly) {
        ModelApprovalDO row = mapper.selectById(instanceId);
        if (row == null || !Objects.equals(row.getModelId(), modelId)
                || !(readOnly ? canView(row, taskId)
                : approvalApi.canHandleTask(row.getBizType(), modelId.toString(), instanceId, taskId))) {
            throw new ServiceException("无权查看该模型审批详情", HttpStatus.FORBIDDEN);
        }
        JSONObject detail = JSON.parseObject(row.getDetailData());
        detail.put("status", row.getStatus());
        detail.put("bizType", row.getBizType());
        detail.put("requestNo", instanceId);
        // 历史发布审批快照缺少数据源类型时按数据源 ID 补齐，避免前端依赖数据源查询权限。
        if (row.getDatasourceId() != null && StringUtils.isBlank(detail.getString("datasourceType"))) {
            String datasourceType = mapper.selectDatasourceType(row.getDatasourceId());
            if (StringUtils.isNotBlank(datasourceType)) {
                detail.put("datasourceType", datasourceType);
            }
        }
        return detail;
    }

    /**
     * 先校验指定任务的查看权限。只有未指定任务的历史入口才允许查找本人在该实例下的可见任务。
     */
    private boolean canView(ModelApprovalDO row, String taskId) {
        String modelId = row.getModelId().toString();
        String instanceId = row.getProcessInstanceId();
        if (approvalApi.canViewTask(row.getBizType(), modelId, instanceId, taskId)) return true;
        // 模型历史入口没有任务 ID，按当前登录人查找本流程中本人可查看的待办或已办。
        return StringUtils.isBlank(taskId)
                && StringUtils.isNotBlank(approvalApi.findViewableTaskId(row.getBizType(), modelId, instanceId));
    }

    /**
     * 锁定与终态通知匹配的在审申请；重复回调或业务类型、模型不匹配时返回 null。
     */
    public ModelApprovalDO lockRunning(ApprovalRespDTO approval) {
        if (StringUtils.isBlank(approval.getProcessInstanceId()) || approval.getStatus() == null
                || !approval.getStatus().isFinished()) throw new ServiceException("模型审批尚未结束");
        // 先锁定本次申请，再判断是否仍在审批中。并发到达的重复通知会读到前一次处理后的状态。
        ModelApprovalDO row = mapper.lockApproval(approval.getProcessInstanceId());
        if (row == null || !ApprovalStatusEnum.RUNNING.name().equals(row.getStatus())
                || !row.getModelId().toString().equals(approval.getBizId())
                || !row.getBizType().equals(approval.getBizType())) return null;
        return row;
    }

    /**
     * 将仍在审批的申请更新为终态。未命中时中止当前事务，避免覆盖其他回调的结果。
     */
    public void finish(ModelApprovalDO row, String status) {
        if (mapper.finish(row.getProcessInstanceId(), status) != 1) {
            throw new ServiceException("模型审批状态已变化");
        }
    }
}
