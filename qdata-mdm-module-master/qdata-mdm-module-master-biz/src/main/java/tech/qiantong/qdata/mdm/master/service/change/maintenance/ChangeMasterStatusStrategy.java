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

package tech.qiantong.qdata.mdm.master.service.change.maintenance;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterModelRespDTO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestDO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestItemDO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterExecuteTaskDO;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataQueryRepository;
import tech.qiantong.qdata.mdm.master.dal.repository.data.maintenance.RecordMutation;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataService;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataVersionService;
import tech.qiantong.qdata.mdm.master.util.MasterLifecycleRules;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** 生命周期操作仅更新权威记录的状态和审计字段。 */
@Component
@RequiredArgsConstructor
public class ChangeMasterStatusStrategy implements MaintenanceStrategy {
    private final MasterDataQueryRepository repository;
    private final IMasterDataService dataService;
    private final IMasterDataVersionService versionService;
    private final MasterMaintenanceValidator validator;

    @Override
    public String changeType() {
        return "STATUS_CHANGE";
    }

    @Override
    public MaintenanceResult execute(MasterExecuteTaskDO task, MasterChangeRequestDO request,
            MasterChangeRequestItemDO item, MasterModelRespDTO model) {
        MaintenanceWritePlan plan = plan(task, request, item, model);
        RecordMutation mutation = plan.getMutation();
        if (repository.updateRecordWithChildren(model.getDatasourceId(), MaintenanceData.table(model), item.getMasterRecordId(),
                mutation.getValues(), model.getColumnMappings(), mutation.getExpectedStatus(), mutation.getChildren()) != 1) {
            throw new ServiceException("主数据状态未更新，记录可能已删除或状态已变化");
        }
        return plan.getResult();
    }

    public Map<Long, MaintenanceResult> executeApproved(MasterExecuteTaskDO task, MasterChangeRequestDO request,
            List<MasterChangeRequestItemDO> items, MasterModelRespDTO model) {
        String action = items.get(0).getChangeType();
        if (items.stream().anyMatch(item -> !action.equals(item.getChangeType()))) {
            throw new ServiceException("同一批状态申请必须使用同一个动作");
        }
        List<Long> recordIds = items.stream().map(MasterChangeRequestItemDO::getMasterRecordId)
                .collect(Collectors.toList());
        Map<Long, MaintenanceResult> results = new LinkedHashMap<>();
        repository.writeRecordsAtomically(model.getDatasourceId(), MaintenanceData.table(model), model.getColumnMappings(),
                recordIds, current -> {
                    validator.validateStatusPermission(request.getApplicantId(), action);
                    Map<Long, String> versions = versionService.getCurrentVersionNumbers(model.getModelId(), recordIds);
                    List<RecordMutation> records = new ArrayList<>(items.size());
                    Date writeTime = new Date();
                    for (MasterChangeRequestItemDO item : items) {
                        Long recordId = item.getMasterRecordId();
                        try {
                            if (!Objects.equals(versions.get(recordId), item.getCurrentVersionNo())) {
                                throw new ServiceException("主数据版本已变化，请重新提交状态申请");
                            }
                            MaintenanceWritePlan plan = planForRecord(request, item, model, current.get(recordId), writeTime);
                            records.add(plan.getMutation());
                            results.put(item.getId(), plan.getResult());
                        } catch (ServiceException ex) {
                            throw new ServiceException("第 " + item.getItemNo() + " 条（主数据ID " + recordId
                                    + "）校验未通过：" + ex.getMessage());
                        }
                    }
                    task.setWriteTime(writeTime);
                    return records;
                });
        return results;
    }

    @Override
    public MaintenanceWritePlan plan(MasterExecuteTaskDO task, MasterChangeRequestDO request,
            MasterChangeRequestItemDO item, MasterModelRespDTO model) {
        validator.validateApplicant(request.getApplicantId(), request.getChangeType());
        validator.validateDataPermission(request.getApplicantId(), model, item.getChangeType(), Collections.emptySet());
        Map<String, Object> current = dataService.getRecord(task.getInstanceId(), item.getMasterRecordId());
        return planForRecord(request, item, model, current, new Date());
    }

    private MaintenanceWritePlan planForRecord(MasterChangeRequestDO request, MasterChangeRequestItemDO item,
            MasterModelRespDTO model, Map<String, Object> current, Date writeTime) {
        String target = MasterLifecycleRules.target(item.getChangeType(), item.getBeforeStatus());
        if (target == null || !target.equals(item.getTargetStatus()))
            throw new ServiceException("状态申请的操作或目标状态不符合生命周期规则");
        if (request.getApplyReason() == null || request.getApplyReason().trim().isEmpty())
            throw new ServiceException("状态申请缺少操作原因");
        Map<String, String> submitted = MaintenanceData.snapshot(item.getBeforeData());
        Map<String, Object> before = new LinkedHashMap<>(submitted);
        before.put("STATUS", item.getBeforeStatus());
        String currentStatus = MaintenanceData.text(MaintenanceData.value(current, "STATUS"));
        if (!Objects.equals(item.getBeforeStatus(), currentStatus)
                || !target.equals(MasterLifecycleRules.target(item.getChangeType(), currentStatus))) {
            throw new ServiceException("主数据状态已变化或不允许此操作，请刷新后重新提交");
        }
        before.putAll(MaintenanceData.compareBusinessSnapshot(model, model.getFields(), submitted, current,
                "请重新提交状态申请"));
        if ("CATEGORY".equalsIgnoreCase(model.getModelType())) {
            before.put("CATEGORY_ID", submitted.get("CATEGORY_ID"));
        }
        Map<String, Object> after = new LinkedHashMap<>(before);
        after.put("STATUS", target);
        Map<String, Object> updates = new LinkedHashMap<>();
        updates.put("STATUS", target);
        systemValue(model, updates, "UPDATED_BY", request.getApplicantName());
        systemValue(model, updates, "UPDATED_BY_ID", String.valueOf(request.getApplicantId()));
        systemValue(model, updates, "UPDATED_TIME", new Timestamp(writeTime.getTime()));
        return new MaintenanceWritePlan(new MaintenanceResult(item.getMasterRecordId(), before, after, currentStatus, target),
                new RecordMutation(item.getId(), item.getMasterRecordId(), updates, currentStatus,
                        MaintenanceData.json(after), Collections.emptyList()));
    }

    private void systemValue(MasterModelRespDTO model, Map<String, Object> values, String key, Object value) {
        if (model.getColumnMappings().containsKey(key)) values.put(key, value);
    }
}
