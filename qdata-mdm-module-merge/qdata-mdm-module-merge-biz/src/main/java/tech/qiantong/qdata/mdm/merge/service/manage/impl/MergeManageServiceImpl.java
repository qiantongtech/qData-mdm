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

package tech.qiantong.qdata.mdm.merge.service.manage.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalApi;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalSubmitReqDTO;
import tech.qiantong.qdata.mdm.master.change.dto.MasterChangeRequestSubmitReqDTO;
import tech.qiantong.qdata.mdm.master.change.dto.MasterChangeRequestSubmitRespDTO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestDO;
import tech.qiantong.qdata.mdm.master.dal.mapper.change.MasterChangeRequestMapper;
import tech.qiantong.qdata.mdm.master.service.change.maintenance.MaintenanceData;
import tech.qiantong.qdata.mdm.master.service.change.service.MasterChangeRequestApi;
import tech.qiantong.qdata.mdm.merge.controller.admin.manage.vo.*;
import tech.qiantong.qdata.mdm.merge.dal.dataobject.*;
import tech.qiantong.qdata.mdm.merge.dal.mapper.manage.*;
import tech.qiantong.qdata.mdm.merge.enums.MergeCodes;
import tech.qiantong.qdata.mdm.merge.service.manage.IMergeManageQualityService;
import tech.qiantong.qdata.mdm.merge.service.manage.IMergeManageQueryService;
import tech.qiantong.qdata.mdm.merge.service.manage.IMergeManageService;
import tech.qiantong.qdata.mdm.merge.approval.MergeResultApprovalHandler;
import tech.qiantong.qdata.mdm.merge.service.source.IMergeSourceSnapshotService;
import tech.qiantong.qdata.mdm.merge.support.MergeAudit;
import tech.qiantong.qdata.mdm.merge.support.MergeJson;
import tech.qiantong.qdata.mdm.merge.support.SourceSnapshot;
import tech.qiantong.qdata.mdm.merge.utils.manage.MergeManageFieldUtils;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedRespDTO;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelColumnDO;
import tech.qiantong.qdata.mdm.model.dal.mapper.base.ModelColumnMapper;
import tech.qiantong.qdata.mdm.model.service.base.service.ModelPublishedApi;

import javax.annotation.Resource;
import java.util.*;

/**
 * 合并管理写操作编排，负责状态流转、事务和业务审计。
 *
 * @author chentangwen
 */
@Service
public class MergeManageServiceImpl implements IMergeManageService {

    @Resource
    private MergePendingMasterMapper mergePendingMasterMapper;

    @Resource
    private MergePendingMasterFieldMapper mergePendingMasterFieldMapper;

    @Resource
    private MergePendingMasterLogMapper mergePendingMasterLogMapper;

    @Resource
    private MergeQualityLogMapper mergeQualityLogMapper;

    @Resource
    private MergeRecordMapper mergeRecordMapper;

    @Resource
    private ModelColumnMapper modelColumnMapper;

    @Resource
    private IMergeManageQueryService mergeManageQueryService;

    @Resource
    private IMergeManageQualityService mergeManageQualityService;

    @Resource
    private IMergeSourceSnapshotService mergeSourceSnapshotService;

    @Resource
    private MasterChangeRequestApi masterChangeRequestApi;

    @Resource
    private MasterChangeRequestMapper masterChangeRequestMapper;

    @Resource
    private ApprovalApi approvalApi;

    @Resource
    private ModelPublishedApi modelPublishedApi;

    /**
     * 合并快照保留原始编码；维护表单按大写逻辑编码取值，日期按模型类型传递。
     */
    static Map<String, String> maintenanceValues(List<MergePendingMasterFieldDO> fields,
                                                 Map<Long, ModelColumnDO> modelColumns) {
        Map<String, String> values = new LinkedHashMap<>();
        for (MergePendingMasterFieldDO field : fields) {
            ModelColumnDO column = modelColumns.get(field.getModelColumnId());
            if (column == null || MergeAudit.text(column.getCode()).isEmpty()
                    || !column.getCode().equalsIgnoreCase(field.getFieldPath())) {
                throw new ServiceException("合并字段与模型不匹配：" + field.getFieldPath());
            }
            if (MergeManageFieldUtils.autoGenerated(column)) continue;
            String code = column.getCode().toUpperCase(Locale.ROOT);
            String type = column.getDataType();
            String value = MergeAudit.text(field.getFinalValue());
            if (("DATE".equalsIgnoreCase(type) || "DATETIME".equalsIgnoreCase(type)
                    || "TIMESTAMP".equalsIgnoreCase(type)) && value.matches("[0-9]{13}")) {
                value = MaintenanceData.fieldText(new Date(Long.parseLong(value)), type);
            }
            if (values.put(code, value) != null) {
                throw new ServiceException("合并字段编码重复：" + code);
            }
        }
        return values;
    }

    /**
     * 分页查询合并结果及关联展示数据。
     */
    @Override
    public PageResult<MergePendingRespVO> page(MergePendingPageReqVO reqVO) {
        return mergeManageQueryService.page(reqVO);
    }

    /**
     * 查询合并结果详情及固定来源候选值。
     */
    @Override
    public MergePendingDetailRespVO detail(Long pendingId) {
        return mergeManageQueryService.detail(pendingId);
    }

    /**
     * 查询合并结果的审批与流转记录分页。
     *
     * @param pendingId 待合并结果编号
     * @param reqVO     分页参数
     * @return 审批与流转记录分页数据
     */
    @Override
    public PageResult<MergePendingApprovalRecordRespVO> approvalRecords(
            Long pendingId, MergePendingLogPageReqVO reqVO) {
        return mergeManageQueryService.approvalRecords(pendingId, reqVO);
    }

    /**
     * 调整结果字段，递增结果版本并使已有质量结论失效。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(MergeFieldAdjustReqVO reqVO, Long operatorId, String operatorName) {
        // 结果调整会递增版本并使旧质量结论失效，后续提交必须基于新版本重新质检。
        MergePendingMasterDO pending = lockPendingOrThrow(reqVO.getPendingId());
        if (!adjustable(pending.getStatus())) {
            throw new ServiceException("当前结果已进入审批或生效，不能修改", HttpStatus.WARN);
        }
        List<MergePendingMasterFieldDO> fields = fields(pending.getId());
        Map<Long, MergePendingMasterFieldDO> byId = new HashMap<>();
        for (MergePendingMasterFieldDO field : fields) {
            byId.put(field.getId(), field);
        }
        Map<Long, ModelColumnDO> columns = columns(pending.getModelId());
        MergeRecordDO record = pending.getMergeRecordId() == null ? null
                : mergeRecordMapper.selectById(pending.getMergeRecordId());
        String processType = record == null ? null : record.getProcessType();
        List<SourceSnapshot> snapshots = mergeSourceSnapshotService.loadGroupSnapshots(
                pending.getObjectGroupId(), new ArrayList<>(columns.values()));
        Set<Long> seen = new HashSet<>();
        boolean changed = false;
        boolean requireAdjustReason = requiresAdjustReason(reqVO, pending);
        // 首次处理允许直接选择其他值；重新处理时，偏离系统推荐值必须说明原因。
        for (MergeFieldAdjustItemVO item : reqVO.getFields()) {
            if (!seen.add(item.getFieldId())) {
                throw new ServiceException("字段不能重复调整", HttpStatus.WARN);
            }
            MergePendingMasterFieldDO field = byId.get(item.getFieldId());
            if (field == null) {
                throw new ServiceException("字段不属于当前待提交结果", HttpStatus.WARN);
            }
            String finalValue = MergeAudit.text(item.getFinalValue());
            ModelColumnDO column = columns.get(field.getModelColumnId());
            String valueError = MergeManageFieldUtils.valueError(column, finalValue);
            if (valueError != null) {
                throw new ServiceException(column.getName() + "：" + valueError, HttpStatus.WARN);
            }
            boolean systemRecommended = isSystemRecommended(item, field, finalValue, column);
            boolean sameChoice = systemRecommended
                    ? MergeCodes.NO.equals(field.getManualOverrideFlag())
                    : MergeCodes.YES.equals(field.getManualOverrideFlag())
                    && Objects.equals(field.getValueSourceType(), item.getValueSourceType())
                    && Objects.equals(field.getSourceVersionId(), item.getSourceVersionId());
            if (MergeAudit.same(field.getFinalValue(), finalValue)
                    && MergeAudit.same(field.getAdjustReason(), MergeAudit.text(item.getAdjustReason()))
                    && sameChoice) {
                continue;
            }
            if (!MergeManageFieldUtils.editable(column)) {
                throw new ServiceException("字段不可人工修改：" + (column == null ? field.getFieldPath() : column.getName()), HttpStatus.WARN);
            }
            applyFieldValue(field, column, item, finalValue, snapshots, processType, requireAdjustReason);
            boolean conflict = MergeCodes.YES.equals(field.getConflictFlag());
            field.setResolvedFlag(!conflict || !finalValue.isEmpty() ? MergeCodes.YES : MergeCodes.NO);
            MergeAudit.touch(field, operatorId, operatorName);
            mergePendingMasterFieldMapper.updateById(field);
            changed = true;
        }
        if (changed) {
            saveAdjustedResult(pending, fields, operatorId, operatorName);
        }
    }

    /**
     * 恢复推荐值或记录人工覆盖；选源必须匹配固定版本，重新处理覆盖推荐值时必须填写原因。
     */
    private void applyFieldValue(MergePendingMasterFieldDO field, ModelColumnDO column,
                                 MergeFieldAdjustItemVO item, String finalValue,
                                 List<SourceSnapshot> snapshots, String processType, boolean requireAdjustReason) {
        String recommended = MergeAudit.text(field.getRecommendedValue());
        boolean systemRecommended = isSystemRecommended(item, field, finalValue, column);
        if (systemRecommended) {
            if (!sameFieldValue(column, finalValue, recommended)) {
                throw new ServiceException("系统推荐项与最终值不一致", HttpStatus.WARN);
            }
            field.setFinalValue(finalValue.isEmpty() ? null : finalValue);
            field.setValueSourceType(systemType(field, processType));
            field.setManualOverrideFlag(MergeCodes.NO);
            field.setAdjustReason(null);
            field.setSourceVersionId(versionOf(snapshots, field.getFieldPath(), recommended, column));
            return;
        }
        if (requireAdjustReason && MergeAudit.text(item.getAdjustReason()).isEmpty()) {
            throw new ServiceException("覆盖默认结果必须填写调整原因", HttpStatus.WARN);
        }
        if (MergeCodes.VALUE_PICK_SOURCE.equals(item.getValueSourceType())) {
            if (!matchesSource(snapshots, field.getFieldPath(), item.getSourceVersionId(), finalValue)) {
                throw new ServiceException("选择的来源值与来源记录不一致", HttpStatus.WARN);
            }
            field.setValueSourceType(MergeCodes.VALUE_PICK_SOURCE);
            field.setSourceVersionId(item.getSourceVersionId());
        } else {
            field.setValueSourceType(MergeCodes.VALUE_MANUAL);
            field.setSourceVersionId(null);
        }
        field.setFinalValue(finalValue);
        field.setManualOverrideFlag(MergeCodes.YES);
        field.setAdjustReason(MergeAudit.cut(MergeAudit.text(item.getAdjustReason()), 1000));
    }

    /**
     * 显式选择标记优先；旧调用按最终值是否等于推荐值兼容处理。
     */
    private boolean isSystemRecommended(MergeFieldAdjustItemVO item, MergePendingMasterFieldDO field,
                                        String finalValue, ModelColumnDO column) {
        return item.getSystemRecommended() != null
                ? item.getSystemRecommended()
                : sameFieldValue(column, finalValue, field.getRecommendedValue());
    }

    /**
     * 布尔字段按语义比较数据库值与“是/否”展示值。
     */
    private boolean sameFieldValue(ModelColumnDO column, String left, String right) {
        String dataType = column == null || column.getDataType() == null
                ? "" : column.getDataType().trim().toUpperCase(java.util.Locale.ROOT);
        if (!"BOOLEAN".equals(dataType) && !"BOOL".equals(dataType)) {
            return MergeAudit.same(left, right);
        }
        return normalizeBooleanValue(left).equals(normalizeBooleanValue(right));
    }

    private String normalizeBooleanValue(String value) {
        String normalized = MergeAudit.text(value).toLowerCase(java.util.Locale.ROOT);
        if ("true".equals(normalized) || "1".equals(normalized) || "是".equals(normalized)
                || "yes".equals(normalized) || "y".equals(normalized)) {
            return "true";
        }
        if ("false".equals(normalized) || "0".equals(normalized) || "否".equals(normalized)
                || "no".equals(normalized) || "n".equals(normalized)) {
            return "false";
        }
        return normalized;
    }

    /**
     * 字段发生变化后递增结果版本，使原质量结论失效并记录调整前后的内容。
     */
    private void saveAdjustedResult(MergePendingMasterDO pending, List<MergePendingMasterFieldDO> fields,
                                    Long operatorId, String operatorName) {
        String before = pending.getResultData();
        String after = resultJson(fields);
        int beforeVersion = pending.getResultVersionNo() == null ? 1 : pending.getResultVersionNo();
        pending.setResultData(after);
        pending.setResultVersionNo(beforeVersion + 1);
        if (!MergeCodes.PENDING_WAIT_CONFIRM.equals(pending.getStatus())) {
            pending.setStatus(MergeCodes.PENDING_WAIT_QUALITY);
        }
        if (MergeCodes.QUALITY_PASS.equals(pending.getQualityStatus())
                || MergeCodes.QUALITY_FAIL.equals(pending.getQualityStatus())
                || MergeCodes.QUALITY_STALE.equals(pending.getQualityStatus())
                || MergeCodes.QUALITY_RUNNING.equals(pending.getQualityStatus())) {
            pending.setQualityStatus(MergeCodes.QUALITY_STALE);
        }
        pending.setErrorMessage(null);
        MergeAudit.touch(pending, operatorId, operatorName);
        mergePendingMasterMapper.updateById(pending);
        writeLog(pending, MergeCodes.LOG_ADJUST, beforeVersion, beforeVersion + 1,
                before, after, operatorId, operatorName, null);
    }

    /**
     * 确认已解决冲突的结果，并在同一事务内执行质量检测。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(MergePendingActionReqVO reqVO, Long operatorId, String operatorName) {
        // 先进入待质量检测状态，再根据模型约束和适用规则的检测结果决定能否提交审批。
        MergePendingMasterDO pending = lockPendingOrThrow(reqVO.getPendingId());
        if (!adjustable(pending.getStatus())) {
            throw new ServiceException("当前状态不允许确认合并", HttpStatus.WARN);
        }
        List<MergePendingMasterFieldDO> fields = fields(pending.getId());
        Map<Long, ModelColumnDO> columns = columns(pending.getModelId());
        for (MergePendingMasterFieldDO field : fields) {
            if (MergeManageFieldUtils.autoGenerated(columns.get(field.getModelColumnId()))) {
                // 自动生成字段由系统处理，不阻塞人工确认；业务字段仍须解决冲突。
                if (!MergeCodes.NO.equals(field.getConflictFlag()) || !MergeCodes.YES.equals(field.getResolvedFlag())) {
                    field.setConflictFlag(MergeCodes.NO);
                    field.setResolvedFlag(MergeCodes.YES);
                    MergeAudit.touch(field, operatorId, operatorName);
                    mergePendingMasterFieldMapper.updateById(field);
                }
                continue;
            }
            ModelColumnDO column = columns.get(field.getModelColumnId());
            String valueError = MergeManageFieldUtils.valueError(column, field.getFinalValue());
            if (valueError != null) {
                throw new ServiceException(column.getName() + "：" + valueError, HttpStatus.WARN);
            }
            if (!MergeCodes.YES.equals(field.getResolvedFlag())) {
                throw new ServiceException("仍存在未解决的字段冲突", HttpStatus.WARN);
            }
        }
        String before = pending.getResultData();
        pending.setResultData(resultJson(fields));
        pending.setStatus(MergeCodes.PENDING_WAIT_QUALITY);
        pending.setConfirmTime(new Date());
        pending.setConfirmerId(operatorId);
        MergeAudit.touch(pending, operatorId, operatorName);
        mergePendingMasterMapper.updateById(pending);
        writeLog(pending, MergeCodes.LOG_CONFIRM, pending.getResultVersionNo(), pending.getResultVersionNo(),
                before, pending.getResultData(), operatorId, operatorName, reqVO.getReason());
        mergeManageQualityService.check(pending, fields, columns, operatorId, operatorName);
    }

    /**
     * 重新检测已确认且未进入审批生效流程的当前结果，包括驳回、撤回和取消结果。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recheck(MergePendingActionReqVO reqVO, Long operatorId, String operatorName) {
        MergePendingMasterDO pending = lockPendingOrThrow(reqVO.getPendingId());
        if (!MergeCodes.PENDING_WAIT_QUALITY.equals(pending.getStatus())
                && !MergeCodes.PENDING_QUALITY_FAIL.equals(pending.getStatus())
                && !MergeCodes.PENDING_WAIT_SUBMIT.equals(pending.getStatus())
                && !MergeCodes.PENDING_REJECTED.equals(pending.getStatus())
                && !MergeCodes.PENDING_WITHDRAWN.equals(pending.getStatus())
                && !MergeCodes.PENDING_CANCELLED.equals(pending.getStatus())) {
            throw new ServiceException("当前结果尚未确认或已进入审批生效流程，不能执行质量检测", HttpStatus.WARN);
        }
        mergeManageQualityService.check(pending, fields(pending.getId()), columns(pending.getModelId()),
                operatorId, operatorName);
    }

    /**
     * 提交质检通过且快照版本与当前结果一致的结果。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(MergePendingActionReqVO reqVO, Long operatorId, String operatorName) {
        // 提交前再次校验结果版本，防止质检期间调整后仍提交旧结果。
        MergePendingMasterDO pending = lockPendingOrThrow(reqVO.getPendingId());
        if (!Objects.equals(pending.getStatus(), MergeCodes.PENDING_WAIT_SUBMIT)
                && !Objects.equals(pending.getStatus(), MergeCodes.PENDING_WITHDRAWN)
                && !Objects.equals(pending.getStatus(), MergeCodes.PENDING_CANCELLED)) {
            throw new ServiceException("质量未通过，不能提交审批", HttpStatus.WARN);
        }
        if (pending.getRequestId() != null) {
            // 生效失败的结果可重新处理；旧申请仍在执行或已经生效时不可再次签发。
            MasterChangeRequestDO previous = masterChangeRequestMapper.selectById(pending.getRequestId());
            if (previous == null || !("4".equals(previous.getExecuteStatus())
                    || ("3".equals(previous.getExecuteStatus()) && Integer.valueOf(0).equals(previous.getSuccessItemCount())))) {
                throw new ServiceException("已有主数据维护申请，不能重复提交", HttpStatus.WARN);
            }
        }
        MergeQualityLogDO qualityLog = pending.getQualityLogId() == null ? null
                : mergeQualityLogMapper.selectById(pending.getQualityLogId());
        if (qualityLog == null || !MergeCodes.QUALITY_PASS.equals(qualityLog.getStatus())
                || !MergeAudit.same(qualityLog.getDataSnapshot(), pending.getResultData())
                || qualityLog.getResultVersionNo() == null
                || !qualityLog.getResultVersionNo().equals(pending.getResultVersionNo())) {
            throw new ServiceException("质量结果已失效，请重新检测", HttpStatus.WARN);
        }
        ModelPublishedRespDTO published = publishedModel(pending);
        String reason = MergeAudit.text(reqVO.getReason());
        if (reason.isEmpty()) {
            reason = "多源融合结果提交";
        }
        if (reason.length() > 500) {
            throw new ServiceException("申请原因不能超过500字", HttpStatus.WARN);
        }
        Map<String, String> values = masterValues(pending);
        String invalid = masterValidationError(published, values);
        if (invalid != null) throw new ServiceException(invalid, HttpStatus.WARN);
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("pendingId", pending.getId().toString());
        form.put("modelName", published.getName());
        form.put("resultData", pending.getResultData());
        form.put("reason", reason);
        ApprovalRespDTO approval = approvalApi.submit(ApprovalSubmitReqDTO.builder()
                .bizType(MergeResultApprovalHandler.BIZ_TYPE).bizId(pending.getId().toString())
                .starterUserId(operatorId).starterName(operatorName).formData(form).build());
        if (approval == null || MergeAudit.text(approval.getProcessInstanceId()).isEmpty()) {
            throw new ServiceException("审批流程未返回实例编号");
        }
        pending.setFlowInstanceId(approval.getProcessInstanceId());
        pending.setStatus(MergeCodes.PENDING_APPROVING);
        if (pending.getRequestId() != null || pending.getErrorMessage() != null) {
            mergePendingMasterMapper.clearPreviousApprovalResult(pending.getId());
            pending.setRequestId(null);
            pending.setErrorMessage(null);
        }
        saveApprovalAction(pending, MergeCodes.LOG_SUBMIT, operatorId, operatorName, reason);
    }

    /**
     * 审批发起及通过时核对模型版本，避免向其他版本的模型写入结果。
     */
    private ModelPublishedRespDTO publishedModel(MergePendingMasterDO pending) {
        ModelPublishedRespDTO published = modelPublishedApi.getPublishedModel(pending.getModelId());
        if (published == null || published.getInstanceId() == null
                || !Objects.equals(published.getVersionId(), pending.getModelVersionId())) {
            throw new ServiceException("当前模型没有可用的成功发布版本，不能提交合并申请", HttpStatus.WARN);
        }
        return published;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishApproval(ApprovalRespDTO approval) {
        MergePendingMasterDO pending = lockPendingOrThrow(Long.valueOf(approval.getBizId()));
        // 回调可能重试或迟于重新提交。持有结果行锁后只处理本次仍在审批的实例。
        if (!MergeCodes.PENDING_APPROVING.equals(pending.getStatus())
                || !Objects.equals(pending.getFlowInstanceId(), approval.getProcessInstanceId())
                || MergeAudit.text(approval.getProcessInstanceId()).isEmpty()) {
            return;
        }
        String action;
        String reason = approval.getStatus().getLabel();
        switch (approval.getStatus()) {
            case APPROVED:
                ModelPublishedRespDTO published = publishedModel(pending);
                Map<String, String> values = masterValues(pending);
                String invalid = masterValidationError(published, values);
                if (invalid != null) {
                    // 已同意的快照不能原地改值。保留实例和通过记录，修正后须重新质检、送审。
                    reason = MergeAudit.cut("审批通过，但未生效：" + invalid + "；请修正后重新提交审批", 500);
                    pending.setErrorMessage(reason);
                    pending.setQualityStatus(MergeCodes.QUALITY_STALE);
                    pending.setStatus(MergeCodes.PENDING_WAIT_CONFIRM);
                } else {
                    reason = "审批通过，已创建主数据维护申请：" + createMasterRequest(pending, published, values);
                    pending.setStatus(MergeCodes.PENDING_WAIT_EFFECT);
                }
                action = MergeCodes.LOG_APPROVED;
                break;
            case REJECTED:
                pending.setStatus(MergeCodes.PENDING_REJECTED);
                action = MergeCodes.LOG_REJECTED;
                break;
            case CANCELLED:
                pending.setStatus(MergeCodes.PENDING_CANCELLED);
                action = MergeCodes.LOG_CANCEL;
                break;
            default:
                throw new ServiceException("合并审批流程尚未结束");
        }
        saveApprovalAction(pending, action, 0L, "审批流程", reason);
    }

    private Map<String, String> masterValues(MergePendingMasterDO pending) {
        return maintenanceValues(fields(pending.getId()), columns(pending.getModelId()));
    }

    private String masterValidationError(ModelPublishedRespDTO published, Map<String, String> values) {
        Map<String, String> errors = masterChangeRequestApi.validateCreateValues(published.getInstanceId(), values);
        return errors.isEmpty() ? null : "主数据字段校验未通过：" + String.join("；", errors.values());
    }

    /**
     * 按本次流程提交日志中的申请人和原因创建主数据申请，并关联申请编号。
     */
    private String createMasterRequest(MergePendingMasterDO pending, ModelPublishedRespDTO published,
                                       Map<String, String> values) {
        MergePendingMasterLogDO submission = mergePendingMasterLogMapper.selectOne(
                new LambdaQueryWrapper<MergePendingMasterLogDO>()
                        .eq(MergePendingMasterLogDO::getPendingId, pending.getId())
                        .eq(MergePendingMasterLogDO::getFlowInstanceId, pending.getFlowInstanceId())
                        .eq(MergePendingMasterLogDO::getActionType, MergeCodes.LOG_SUBMIT)
                        .eq(MergePendingMasterLogDO::getValidFlag, MergeCodes.YES));
        if (submission == null || pending.getRequestId() != null) {
            throw new ServiceException("合并审批提交记录或维护申请关联异常");
        }
        MasterChangeRequestSubmitReqDTO request = new MasterChangeRequestSubmitReqDTO();
        request.setInstanceId(published.getInstanceId());
        request.setMode("CREATE");
        request.setApplicantId(submission.getOperatorId());
        request.setApplyReason(submission.getReason());
        request.setValues(values);
        MasterChangeRequestSubmitRespDTO submitted = masterChangeRequestApi.submit(request);
        if (submitted == null || submitted.getRequestId() == null
                || submitted.getRequestId().trim().isEmpty()) {
            throw new ServiceException("主数据申请创建失败");
        }
        Long requestId;
        try {
            requestId = Long.valueOf(submitted.getRequestId());
        } catch (NumberFormatException ex) {
            throw new ServiceException("主数据申请编号无效");
        }
        pending.setRequestId(requestId);
        return submitted.getRequestNo();
    }

    /**
     * 撤回审批中的流程，同时记录操作人和业务日志。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(MergePendingActionReqVO reqVO, Long operatorId, String operatorName) {
        MergePendingMasterDO pending = cancelRunningApproval(reqVO);
        pending.setStatus(MergeCodes.PENDING_WITHDRAWN);
        saveApprovalAction(pending, MergeCodes.LOG_WITHDRAW, operatorId, operatorName, reqVO.getReason());
    }

    /**
     * 取消审批中的流程，同时记录操作人和业务日志。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(MergePendingActionReqVO reqVO, Long operatorId, String operatorName) {
        MergePendingMasterDO pending = cancelRunningApproval(reqVO);
        pending.setStatus(MergeCodes.PENDING_CANCELLED);
        saveApprovalAction(pending, MergeCodes.LOG_CANCEL, operatorId, operatorName, reqVO.getReason());
    }

    /**
     * 核对引擎撤销结果，防止审批先结束但回调尚未送达时被本地撤回覆盖。
     */
    private MergePendingMasterDO cancelRunningApproval(MergePendingActionReqVO reqVO) {
        MergePendingMasterDO pending = lockPendingOrThrow(reqVO.getPendingId());
        if (!MergeCodes.PENDING_APPROVING.equals(pending.getStatus()) || pending.getRequestId() != null) {
            throw new ServiceException("只有审批中的结果可以撤回或取消", HttpStatus.WARN);
        }
        String bizId = pending.getId().toString();
        approvalApi.cancel(MergeResultApprovalHandler.BIZ_TYPE, bizId, reqVO.getReason());
        ApprovalRespDTO latest = approvalApi.getLatest(MergeResultApprovalHandler.BIZ_TYPE, bizId);
        if (latest == null || latest.getStatus() != ApprovalStatusEnum.CANCELLED
                || !Objects.equals(latest.getProcessInstanceId(), pending.getFlowInstanceId())) {
            throw new ServiceException("流程未撤销，请刷新后查看审批状态", HttpStatus.WARN);
        }
        return pending;
    }

    /**
     * 审批状态、流程关联及对应操作日志同时提交。
     */
    private void saveApprovalAction(MergePendingMasterDO pending, String action, Long operatorId,
                                    String operatorName, String reason) {
        MergeAudit.touch(pending, operatorId, operatorName);
        mergePendingMasterMapper.updateById(pending);
        writeLog(pending, action, pending.getResultVersionNo(),
                pending.getResultVersionNo(), pending.getResultData(), pending.getResultData(),
                operatorId, operatorName, reason);
    }

    /**
     * 重新提交结果，使用与首次提交相同的状态和版本校验。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resubmit(MergePendingActionReqVO reqVO, Long operatorId, String operatorName) {
        submit(reqVO, operatorId, operatorName);
    }

    /**
     * 按有效字段构造结果 JSON，供调整和确认使用。
     */
    private String resultJson(List<MergePendingMasterFieldDO> fields) {
        Map<String, String> data = new LinkedHashMap<>();
        for (MergePendingMasterFieldDO field : fields) {
            data.put(field.getFieldPath(), MergeAudit.text(field.getFinalValue()));
        }
        return MergeJson.toJson(data);
    }

    /**
     * 人工选源必须匹配当前候选组的固定版本和字段值。
     */
    private boolean matchesSource(List<SourceSnapshot> snapshots, String fieldPath, Long versionId, String value) {
        if (versionId == null) {
            return false;
        }
        for (SourceSnapshot snapshot : snapshots) {
            if (versionId.equals(snapshot.getVersionId())
                    && MergeAudit.same(snapshot.getValues().get(fieldPath), value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 恢复推荐值时，从固定快照中恢复对应的来源版本。
     */
    private Long versionOf(List<SourceSnapshot> snapshots, String fieldPath, String value, ModelColumnDO column) {
        for (SourceSnapshot snapshot : snapshots) {
            if (sameFieldValue(column, snapshot.getValues().get(fieldPath), value)) {
                return snapshot.getVersionId();
            }
        }
        return null;
    }

    /**
     * 恢复推荐值时按生存规则及原处理类型恢复值来源类型。
     */
    private String systemType(MergePendingMasterFieldDO field, String processType) {
        if (field.getSurvivorRuleId() != null) {
            return MergeCodes.VALUE_SURVIVOR;
        }
        if (MergeCodes.PROCESS_SINGLE.equals(processType)) {
            return MergeCodes.VALUE_SINGLE_DEFAULT;
        }
        return MergeCodes.VALUE_FALLBACK;
    }

    /**
     * 允许调整尚未进入审批生效流程的结果，包括退回、撤回和取消结果。
     */
    private boolean adjustable(String status) {
        return (MergeCodes.PENDING_WAIT_CONFIRM.equals(status) || MergeCodes.PENDING_WAIT_QUALITY.equals(status)
                || MergeCodes.PENDING_QUALITY_FAIL.equals(status) || MergeCodes.PENDING_WAIT_SUBMIT.equals(status)
                || MergeCodes.PENDING_REJECTED.equals(status))
                || Objects.equals(status, MergeCodes.PENDING_WITHDRAWN)
                || Objects.equals(status, MergeCodes.PENDING_CANCELLED);
    }

    /**
     * 首次处理不要求填写调整原因；重新处理入口要求对偏离系统推荐值的字段填写原因。
     * 未传入口模式的旧调用按当前处理状态兼容判断。
     */
    private boolean requiresAdjustReason(MergeFieldAdjustReqVO reqVO, MergePendingMasterDO pending) {
        String mode = MergeAudit.text(reqVO.getProcessingMode());
        String status = pending.getStatus();
        boolean reprocessStatus = MergeCodes.PENDING_QUALITY_FAIL.equals(status)
                || MergeCodes.QUALITY_FAIL.equals(pending.getQualityStatus())
                || MergeCodes.PENDING_REJECTED.equals(status)
                || Objects.equals(status, MergeCodes.PENDING_WITHDRAWN)
                || Objects.equals(status, MergeCodes.PENDING_CANCELLED);
        if (!mode.isEmpty() && !"start".equalsIgnoreCase(mode) && !"reprocess".equalsIgnoreCase(mode)) {
            throw new ServiceException("字段调整处理模式无效", HttpStatus.WARN);
        }
        return reprocessStatus || "reprocess".equalsIgnoreCase(mode);
    }

    /**
     * 一次加载当前模型字段并按编号索引。
     */
    private Map<Long, ModelColumnDO> columns(Long modelId) {
        Map<Long, ModelColumnDO> result = new HashMap<>();
        List<ModelColumnDO> rows = modelColumnMapper.selectList(
                new LambdaQueryWrapper<ModelColumnDO>()
                        .eq(ModelColumnDO::getModelId, modelId));
        for (ModelColumnDO row : rows) {
            result.put(row.getId(), row);
        }
        return result;
    }

    /**
     * 按字段编号顺序加载有效结果字段。
     */
    private List<MergePendingMasterFieldDO> fields(Long pendingId) {
        return mergePendingMasterFieldMapper.selectList(
                new LambdaQueryWrapper<MergePendingMasterFieldDO>()
                        .eq(MergePendingMasterFieldDO::getPendingId, pendingId)
                        .eq(MergePendingMasterFieldDO::getValidFlag, MergeCodes.YES)
                        .orderByAsc(MergePendingMasterFieldDO::getId));
    }

    /**
     * 与结果更新同一事务保存操作、前后版本、内容及操作人。
     */
    private void writeLog(MergePendingMasterDO pending, String action, Integer beforeVersion, Integer afterVersion,
                          String before, String after, Long operatorId, String operatorName, String reason) {
        MergePendingMasterLogDO log = new MergePendingMasterLogDO();
        log.setPendingId(pending.getId());
        log.setActionType(action);
        log.setFlowInstanceId(pending.getFlowInstanceId());
        log.setRequestId(pending.getRequestId());
        log.setBeforeVersionNo(beforeVersion);
        log.setAfterVersionNo(afterVersion);
        log.setBeforeData(before);
        log.setAfterData(after);
        log.setOperatorId(operatorId == null ? 0L : operatorId);
        log.setOperatorName(operatorName);
        log.setOperateTime(new Date());
        log.setReason(MergeAudit.cut(reason, 500));
        log.setValidFlag(MergeCodes.YES);
        log.setDelFlag(MergeCodes.NO);
        MergeAudit.fill(log, operatorId, operatorName);
        mergePendingMasterLogMapper.insert(log);
    }

    /**
     * 写操作在事务内获取结果行锁，后续状态及版本校验均使用最新记录。
     */
    private MergePendingMasterDO lockPendingOrThrow(Long pendingId) {
        MergePendingMasterDO pending = mergePendingMasterMapper.selectByIdForUpdate(pendingId);
        if (pending == null || !MergeCodes.YES.equals(pending.getValidFlag())) {
            throw new ServiceException("待提交结果不存在", HttpStatus.WARN);
        }
        return pending;
    }
}
